package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.core.secure.consumer.exception.IdAccesoNotFoundException;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerException;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.util.ErrorConsumerHandler;
import com.gs.ftt.streaming.common.util.ErrorUtil;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IteratorUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.RecordDeserializationException;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.serialization.Deserializer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Builder
public class ConsumerWorker<K, V> implements Runnable {
  @Getter
  private final KafkaConsumer<K, V> kafkaConsumer;
  private final Method method;
  private final Object consumerInstance;
  private final String topic;
  private final int retries;
  private final CipherManager manager;
  private final boolean secure;
  private boolean ctlSuccess;
  private int failCount;
  private final String algorithm;
  private boolean running;
  private final ConsumerProperties consumerProperties;
  private final ErrorConsumerHandler<K, V> errorHandler;
  private List<ConsumerRecord<K, V>> outputRecords;
  private Throwable currenetError;
  private boolean emptyPoll;
  @Setter
  @Getter
  private Map<Integer, Long> offsets;

  private Long pollDurationTime;

  private Deserializer<?> keyDeserializer;
  private Deserializer<?> valueDeserializer;

  @Override
  public void run() {
    try {
      this.ctlSuccess = true;
      this.failCount = 0;
      this.kafkaConsumer.subscribe(List.of(this.topic), new PartitionListener(this));
      do {

      } while (this.kafkaConsumer.subscription().isEmpty());


      while (this.running) {
        this.readMessages();
      }
      this.shutDown();
    } catch (RuntimeException e) {
      log.info("Inconvenient: Stopping consumer {}", e.getMessage());
      kafkaConsumer.unsubscribe();
      kafkaConsumer.close();
    }

  }

  protected void readMessages() {

    this.processMessages();
    if (this.emptyPoll) {
      return;
    }

    if (this.ctlSuccess) {
      log.info("Commit messages");
      this.commit();
      this.failCount = 0;
    } else {
      this.failCount += 1;
      // If last read failed
      if(this.failCount > this.retries){
        if(this.currenetError == null){
          this.currenetError = new SecureConsumerException("User failed to consume messages");
        }
        this.errorHandler.handle(this.topic, this.outputRecords, this.currenetError);
        this.commit();
        log.info("Committing invalid messages");
        this.failCount = 0;
      }
      else{
        for(Integer partition: this.offsets.keySet()){
          this.kafkaConsumer.seek(new TopicPartition(topic, partition), this.offsets.get(partition));
        }
        log.info("Retrying message: {}", this.failCount);
      }
    }
    // Reset in case there are not messages
    this.ctlSuccess = true;
    this.currenetError = null;
    this.outputRecords = null;

  }

  private void processMessages(){
    try{
      ConsumerRecords<K, V> records = kafkaConsumer.poll(Duration.ofMillis(this.pollDurationTime));
      if(records == null || records.isEmpty()){
        this.emptyPoll = true;
        return;
      }
      else{
        this.emptyPoll = false;
      }

      this.outputRecords = IteratorUtils.toList(records.iterator());


      outputRecords.parallelStream()
          .forEach(this::decrypt);

      this.ctlSuccess = this.handleRecord(outputRecords);

    }
    catch (RuntimeException e){
      this.ctlSuccess = false;
      if(e instanceof RecordDeserializationException exception){
        long nextOffset = exception.offset() + 1;
        this.kafkaConsumer.seek(new TopicPartition(this.topic, exception.topicPartition().partition()), nextOffset);
        this.offsets.put(exception.topicPartition().partition(), nextOffset);
        this.emptyPoll = true;
        log.info("Deserialization error: {}", e.getMessage());
      }
      this.currenetError = e;
      log.info("Inconvenient consuming message: {}", e.getMessage());
    }
  }

  private void commit(){
    this.updateOffsets();
    this.kafkaConsumer.commitSync();
  }

  public boolean handleRecord(List<ConsumerRecord<K, V>> outputRecords) {
    boolean success ;
    try{
      success = ConsumerWorker.invokeMethod(method, consumerInstance, outputRecords);
    }
    catch (SecureConsumerException e) {
      log.info("Inconvenient consuming message {}", ErrorUtil.getCause(e));
      throw e;
    }
    return success;
  }

  void decrypt(ConsumerRecord<?,?> item){
    if(!this.secure){
      return;
    }
    Header headerIdAcceso = item.headers().lastHeader("idAcceso");
    if(headerIdAcceso == null){
      log.info("Inconvenient: There isn't access-id in headers");
      throw new IdAccesoNotFoundException();
    }

    String idAcceso = new String(headerIdAcceso.value());

    Access acceso = this.manager.getAccesos(idAcceso);

    if(acceso == null){
      log.info("Inconvenient: Cannot find keys");
      throw new IdAccesoNotFoundException();
    }

    AbstractCipherTool abstractTool = this.manager.cipherEntranceTool(this.algorithm, acceso);
    abstractTool.decrypt(item.value());
  }

  public void shutDown(){
    log.info("Unsubscribing");
    this.kafkaConsumer.unsubscribe();
    this.kafkaConsumer.close();
    log.info("successfully closed");
    this.keyDeserializer.close();
    this.valueDeserializer.close();
  }
  public void stop(){
    this.running = false;
  }

  public void updateOffsets(){
    for(Integer partition: this.offsets.keySet()){
      long offset = this.kafkaConsumer.position(new TopicPartition(this.topic, partition));
      this.offsets.put(partition, offset);
      log.info("freeze partition state {} {}", partition , offset);
    }
  }


  public static <K, V> Boolean invokeMethod(Method method, Object consumerInstance, List<ConsumerRecord<K, V>> records){
    try {
      return (Boolean) method.invoke(consumerInstance, records);
    }
    catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
      Throwable actualException = ((InvocationTargetException) e).getTargetException();
      log.info("Inconvenient starting listener {}", String.valueOf(actualException));
      throw new SecureConsumerException(String.valueOf(actualException), e);
    }
  }


}

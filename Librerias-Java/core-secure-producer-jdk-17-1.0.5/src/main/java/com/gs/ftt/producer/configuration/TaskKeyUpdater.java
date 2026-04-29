package com.gs.ftt.producer.configuration;

import com.gs.ftt.cipher.algorithms.aes.AesCipherTool;
import com.gs.ftt.cipher.algorithms.fpe.FpeCipherTool;
import com.gs.ftt.cipher.algorithms.rsa.RsaCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.producer.exception.SecureProducerException;
import com.gs.ftt.producer.models.GlobalProducerProperties;
import com.gs.ftt.producer.serialization.CipherSingleton;
import com.gs.ftt.producer.util.SeekToEndAtRebalance;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.util.ErrorUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerGroupMetadata;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.TopicPartition;

import javax.crypto.Cipher;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Set;

@Slf4j
public class TaskKeyUpdater implements Runnable {

  private boolean running;

  private KafkaConsumer<String, Access> kafkaConsumer;

  private KeyTaskConfigSync keyTaskConfigSync;

  private GlobalProducerProperties globalProperties;

  private Set<TopicPartition> partitions;

  public TaskKeyUpdater(Properties properties, GlobalProducerProperties globalProperties, KeyTaskConfigSync keyTaskConfigSync){
    this.keyTaskConfigSync = keyTaskConfigSync;
    try{
      this.kafkaConsumer = new KafkaConsumer<>(properties);
    }
    catch (KafkaException exception){
      String detail = ErrorUtil.getCause(exception);
      log.info("Inconvenient creating consumer for key update task: {} {}", String.valueOf(exception), detail);
      Throwable cause = exception.getCause();
      if(cause != null){
        throw new SecureProducerConfigException(cause.getMessage());
      }
      throw new SecureProducerConfigException(exception.getMessage());
    }

    this.running = true;
    this.globalProperties = globalProperties;
  }

  public boolean stopOnEmptyPartitions(boolean success){
    if(!this.globalProperties.isWaitKeyUpdater()){
      return true;
    }
    try {
      this.keyTaskConfigSync.finish(success);
    }
    catch (InterruptedException e) {
      log.info("Key update interrupted", e);
      Thread.currentThread().interrupt();
      throw new SecureProducerException("Inconvenient on key update task: " + e.getMessage());
    }
    return success;
  }

  @Override
  public void run() {
    if(!this.stopOnEmptyPartitions(this.inititalConfig())){
      return;
    }

    try{
      while (this.running){
        this.handleRecords();
      }
      this.shutDown();
    }
    catch (RuntimeException e){
      log.info("Stopping consumer {}", e.getMessage());
      kafkaConsumer.unsubscribe();
      kafkaConsumer.close();
    }

  }

  private boolean getPartitions(Integer chunks){
    Integer chucksCount = 0;
    boolean status = true;
    while (chucksCount < chunks){
      this.kafkaConsumer.poll(Duration.ofMillis(this.globalProperties.getDurationChunk()));

      this.partitions = kafkaConsumer.assignment();

      if(!this.partitions.isEmpty()){
        break;
      }

      if((chucksCount >= chunks - 1)){
        log.info("Cannot find enough partitions in topic: {}", this.globalProperties.getSecurityTopic());
        log.debug("You could try to increment the number of partitions");
        status = false;
      }

      chucksCount++;
    }
    log.debug("Number of chunks: {} chunk size: {}", chucksCount, this.globalProperties.getDurationChunk());
    return status;
  }

  private boolean inititalConfig(){
    this.kafkaConsumer.subscribe(List.of(this.globalProperties.getSecurityTopic()),
        new SeekToEndAtRebalance(this.kafkaConsumer)
    );

    int chunks = Math.round(
        (float) this.globalProperties.getInitialPollDuration() / this.globalProperties.getDurationChunk()
    );

    if(!this.getPartitions(chunks)){
      return false;
    }

    ConsumerGroupMetadata groupMetadata = this.kafkaConsumer.groupMetadata();

    log.debug("groupId " + groupMetadata.groupId());
    log.debug("groupInstanceId " + groupMetadata.groupInstanceId());
    log.debug("generationId " + groupMetadata.generationId());
    log.debug("memberId " + groupMetadata.memberId());

    this.kafkaConsumer.seekToEnd(Collections.emptyList());


    this.kafkaConsumer.endOffsets(this.partitions).forEach((TopicPartition partition, Long offset)->{
      long updateOffset = offset - 1;
      if(updateOffset < 0){
        updateOffset = 0;
      }
      kafkaConsumer.seek(partition, updateOffset);
    });
    return true;
  }

  private void handleRecords(){
    ConsumerRecords<String, Access> records = kafkaConsumer.poll(
        Duration.ofMillis(this.globalProperties.getPollDuration())
    );
    int numRecords = 0;
    for (ConsumerRecord<String, Access> consumerRecord : records) {

      try {
        numRecords += 1;
        log.info("Number of read keys {}", numRecords);
        Access accesos = consumerRecord.value();

        CipherSingleton.setCurrentCipherId(accesos.getAccessId());
        log.info("recovering keys");

        TaskKeyUpdater.createAesCipher(accesos);
        TaskKeyUpdater.createRsaCipher(accesos);
        TaskKeyUpdater.createFpeCipher(accesos);


      }
      catch (Throwable e) {
        log.info("Inconvenient consuming access message {}", e.getMessage());
        CipherSingleton.setCurrentCipherId(null);
        CipherSingleton.setInstance(KafkaConstants.AES, null);
        CipherSingleton.setInstance(KafkaConstants.RSA, null);
        CipherSingleton.setInstance(KafkaConstants.FPE, null);
        break;
      }
    }
  }

  protected static void createAesCipher(Access access){
    try{
      CipherSingleton.setInstance(KafkaConstants.AES,
          new AesCipherTool(access.getSymmetricCode(),access.getAuthenticationHashCode(), Cipher.ENCRYPT_MODE)
      );
    }
    catch (RuntimeException e){
      log.info("Inconvenient initializing AES cipher {}", e.getMessage());
    }
  }

  protected static void createRsaCipher(Access access){
    try{
      CipherSingleton.setInstance(KafkaConstants.RSA,
          new RsaCipherTool(access.getPublicAccess(), Cipher.ENCRYPT_MODE)
      );
    }
    catch (RuntimeException e){
      log.info("Inconvenient initializing RSA cipher {}", e.getMessage());
    }
  }

  protected static void createFpeCipher(Access access){
    try{
      CipherSingleton.setInstance(KafkaConstants.FPE,
          new FpeCipherTool(access.getKey(), access.getTweak(), access.getAlphabet(), Cipher.ENCRYPT_MODE)
      );
    }
    catch (RuntimeException e){
      log.info("Inconvenient initializing FPE cipher {}", e.getMessage());
    }
  }

  public void shutDown(){
    log.info("Desuscribiendo");
    this.kafkaConsumer.unsubscribe();
    this.kafkaConsumer.close();
    log.info("Cerrado exitosamente");

  }
  public void stop(){
    this.running = false;

  }
}

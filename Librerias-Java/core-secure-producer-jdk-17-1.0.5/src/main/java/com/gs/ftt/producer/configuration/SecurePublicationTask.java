package com.gs.ftt.producer.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.circuit.breaker.exceptions.OpenCircuitException;
import com.gs.ftt.producer.exception.SecureProducerException;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import com.gs.ftt.producer.util.HandlerCallBack;
import com.gs.ftt.streaming.common.model.AvroEvent;
import com.gs.ftt.streaming.common.model.Event;
import com.gs.ftt.streaming.common.model.EventAvro;
import com.gs.ftt.streaming.common.model.Transaccion;
import com.gs.ftt.streaming.common.model.TransaccionAvro;
import com.gs.ftt.streaming.common.model.TransactionAvro;
import com.gs.ftt.streaming.common.util.ErrorUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.AvroTypeException;
import org.apache.avro.SchemaParseException;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.commons.lang.SerializationException;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.errors.RetriableException;

@Slf4j
public class SecurePublicationTask<K, V> implements Runnable {
  private final KafkaProducer<K, V> producer;
  private final String topic;
  private final ErrorHandler<K> errorHandler;
  private final K key;
  private final V value;
  private final ProducerCircuitBreaker circuitBreaker;
  private final String id;
  private final SuccessHandler<K, V> successHandler;
  private final ObjectMapper objectMapper;
  private String messageCopy;

  public SecurePublicationTask(KafkaProducer<K, V> producer, String topic,
                               SuccessHandler<K, V> successHandler, ErrorHandler<K> errorHandler, K key, V value,
                               ProducerCircuitBreaker circuitBreaker,
                               String folio, boolean immutable) {
    this.producer = producer;
    this.topic = topic;
    this.errorHandler = errorHandler;
    this.successHandler = successHandler;
    this.key = key;
    this.circuitBreaker = circuitBreaker;
    this.id = folio;
    this.objectMapper = new ObjectMapper();
    if (immutable) {
      this.value = copy(objectMapper, value);
    } else {
      this.value = value;
    }
  }

  @Override
  public void run() {
    this.addFolio(value);
    log.info("Sending message to kafka id: {}", this.id);

    try{
      if(
          TransactionAvro.class.isAssignableFrom(this.value.getClass()) ||
              TransaccionAvro.class.isAssignableFrom(this.value.getClass()) ||
              SpecificRecordBase.class.isAssignableFrom(this.value.getClass())
      ){
        messageCopy = this.value.toString();
      }
      else{
        messageCopy = this.objectMapper.writeValueAsString(this.value);
      }

    }
    catch (Exception e){
      log.info("Inconvenient copying the message {}", e.getMessage());
    }

    if(this.circuitBreaker.isOpen()){
      this.errorHandler.handle(this.id, this.topic,key, messageCopy, new OpenCircuitException());
    }
    else{
      this.send(this.key, this.value);
    }
  }

  public void send(K key, V message){


    try{
      this.sendAndThrow(key, message, messageCopy);
    }
    catch (RuntimeException e){
      this.circuitBreaker.fail();
      if(this.errorHandler != null){
        this.errorHandler.handle(this.id, this.topic, key, messageCopy, e);
      }
      else{
        throw e;
      }
    }

  }

  public void sendAndThrow(K key, V message, String messageCopy){
    try{
      this.producer.send(new ProducerRecord<>(this.topic, key, message),
          new HandlerCallBack<>(
              this.id,  this.successHandler, this.errorHandler, this.circuitBreaker,
              this.topic, key, message, messageCopy
          )
      );
    }
    catch (AvroTypeException e) {
      log.info(ErrorUtil.getCause(e));
      // Manejo específico para AvroTypeException
      throw new SecureProducerException("Type inconvenient on avro schema");
    }
    catch (SchemaParseException e) {
      log.info(ErrorUtil.getCause(e));
      // Manejo específico para SchemaParseException
      throw new SecureProducerException("Schema parse inconvenient");
    }
    catch (SerializationException e) {
      log.info(ErrorUtil.getCause(e));
      // Manejo específico para SerializationException
      throw new SecureProducerException("Serialization inconvenient");
    }
    catch (RetriableException e) {
      log.info(ErrorUtil.getCause(e));
      // Manejo de excepciones transitorias
      // Implementar lógica de reintento
      throw new SecureProducerException(e.getMessage());
    }
    catch (KafkaException e) {
      log.info(ErrorUtil.getCause(e));
      // Manejo específico para KafkaException
      throw new SecureProducerException(e.getMessage());
    }
    catch (RuntimeException e) {
      log.info(ErrorUtil.getCause(e));
      // Manejo genérico para cualquier otra excepción
      throw new SecureProducerException("Inspected inconvenient " + e.getMessage());
    }

  }

  private void addFolio(V value) {

    if(Event.class.isAssignableFrom(value.getClass())){
      Transaccion transaccion = ((Event) value).getTransaccion();
      transaccion.setId(this.id);
    }

    if(AvroEvent.class.isAssignableFrom(value.getClass())){
      TransaccionAvro transaccion = ((AvroEvent) value).getTransaccion();
      transaccion.setId(this.id);
    }

    if(EventAvro.class.isAssignableFrom(value.getClass())){
      TransactionAvro transaccion = ((EventAvro) value).getTransaction();
      transaccion.setId(this.id);
    }
  }

  public static <T> T copy(ObjectMapper objectMapper, T value){
    T messageCopy = null;
    try{
      if(
          TransactionAvro.class.isAssignableFrom(value.getClass()) ||
              TransaccionAvro.class.isAssignableFrom(value.getClass()) ||
              SpecificRecordBase.class.isAssignableFrom(value.getClass())
      ){
        messageCopy = (T) objectMapper.readValue(value.toString(), value.getClass());
      }
      else{
        messageCopy = (T) objectMapper.readValue(objectMapper.writeValueAsString(value), value.getClass());
      }
      return messageCopy;

    }
    catch (Exception e){
      log.info("Inconvenient copying the message {}", e.getMessage());
      return value; // Return the original value if copy fails
    }
  }

}

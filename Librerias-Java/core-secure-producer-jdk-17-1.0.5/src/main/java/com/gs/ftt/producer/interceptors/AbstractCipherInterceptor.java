package com.gs.ftt.producer.interceptors;

import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.cipher.exception.CryptoException;
import com.gs.ftt.producer.serialization.CipherSingleton;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;

import java.util.Map;

@Slf4j
public abstract class AbstractCipherInterceptor implements ProducerInterceptor<Object, Object> {

  private AbstractCipherTool cipher;

  private String algorithm;
  protected AbstractCipherInterceptor(String algorithm) {
    this.algorithm = algorithm;
  }

  @Override
  public ProducerRecord<Object, Object> onSend(ProducerRecord<Object, Object> producerRecord) {

    String accessId = CipherSingleton.getCurrentCipherId();

    if(accessId == null){
      return AbstractCipherInterceptor.invalidResponse(producerRecord);
    }

    try {
      Object value = producerRecord.value();
      CipherSingleton.getInstance(this.algorithm).encrypt(value);
      ProducerRecord<Object, Object> newRecord =
        new ProducerRecord<>(producerRecord.topic(), producerRecord.key(), value);
      newRecord.headers().add("idAcceso", accessId.getBytes());
      return newRecord;
    }
    catch (CryptoException e) {
      log.info("access id {}",accessId );
      log.info("Encryption inconvenient {}", e);
      return AbstractCipherInterceptor.invalidResponse(producerRecord);
    }
  }

  public static ProducerRecord<Object, Object> invalidResponse(ProducerRecord<Object,Object> producerRecord) {
    return new ProducerRecord<>(producerRecord.topic(), producerRecord.key(), KafkaConstants.NO_KEYS_FLAG);
  }

  @Override
  public void onAcknowledgement(RecordMetadata metadata, Exception exception) {

  }

  @Override
  public void close() {

  }

  @Override
  public void configure(Map<String, ?> configs) {

  }
}

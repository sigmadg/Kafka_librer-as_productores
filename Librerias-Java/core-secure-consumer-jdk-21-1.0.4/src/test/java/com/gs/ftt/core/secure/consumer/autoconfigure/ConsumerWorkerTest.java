package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.gs.ftt.cipher.algorithms.aes.AesCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.core.secure.consumer.autoconfigure.mocks.FakeIteratorTest;
import com.gs.ftt.core.secure.consumer.autoconfigure.mocks.FakeObjectFactoryTest;
import com.gs.ftt.core.secure.consumer.autoconfigure.mocks.ObjetoATest;
import com.gs.ftt.core.secure.consumer.exception.IdAccesoNotFoundException;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerException;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.util.LoggingConsumerHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.common.record.TimestampType;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
public class ConsumerWorkerTest {

  private final KafkaConsumer<Object,Object> kafkaConsumer;
  private final Method method;
  private final Object consumerInstance;
  private final CipherManager cipherManager;
  private final ConsumerRecords<Object, Object> mockRecords;
  private final ConsumerRecord<Object, Object> consumerRecord;
  private ConsumerWorker<?,?> worker;

  private final static String TOPIC = "TP-PRUEBA-ADD";


  private ConsumerWorker<?,?> getWorker(ConsumerProperties consumerProps){
    return ConsumerWorker.builder()
        .running(true)
        .method(method)
        .consumerInstance(consumerInstance)
        .retries(consumerProps.getRetries())
        .topic(TOPIC)
        .algorithm(consumerProps.getAlgorithm())
        .manager(cipherManager)
        .secure(consumerProps.getSecure())
        .kafkaConsumer(kafkaConsumer)
        .keyDeserializer(new StringDeserializer())
        .valueDeserializer(new StringDeserializer())
        .errorHandler(new LoggingConsumerHandler())
        .pollDurationTime(100L)
        .offsets(new HashMap<>())
        .build();
  }

  public ConsumerWorkerTest() {
    this.kafkaConsumer = Mockito.mock(KafkaConsumer.class);
    this.method = Mockito.mock(Method.class);
    this.consumerInstance = Mockito.mock(Object.class);
    this.cipherManager = Mockito.mock(CipherManager.class);
    this.mockRecords = Mockito.mock(ConsumerRecords.class);
    this.consumerRecord = Mockito.mock(ConsumerRecord.class);

  }

  @BeforeEach
  void setup() {
    Mockito.reset(kafkaConsumer, method, consumerInstance, cipherManager, mockRecords, consumerRecord); // Reset mock before each test
  }


  /**
   * checks the worker consumer process
   * consumes a valid message, invokes the method and commit the offsets
   */
  @Test
  public void workerTest() throws InvocationTargetException, IllegalAccessException, InterruptedException {
    ConsumerProperties consumerProps = new ConsumerProperties();
    consumerProps.setRetries(2);
    consumerProps.setPollDurationTime(100L);
    consumerProps.setSecure(false);

    ConsumerRecords<Object, Object> mockRecords = Mockito.mock(ConsumerRecords.class);
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    Iterator<ConsumerRecord<Object, Object>> mockRecordsIterator = new FakeIteratorTest(consumerRecord);

    Mockito.when(mockRecords.iterator()).thenReturn(mockRecordsIterator);

    Mockito.when(method.invoke(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenReturn(true);

    TopicPartition topicPartition = new TopicPartition(TOPIC, 0);
    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> records = Map.of(topicPartition, List.of(consumerRecord));

    ReflectionTestUtils.setField(mockRecords, "records", records);

    Mockito.when(kafkaConsumer.poll(ArgumentMatchers.any())).thenReturn(mockRecords);
    Mockito.when(kafkaConsumer.subscription()).thenReturn(Set.of(TOPIC));

    ConsumerWorker<?, ?> worker = this.getWorker(consumerProps);


    Thread th1 = new Thread(worker);
    th1.start();

    while(mockRecordsIterator.hasNext()){
      Thread.sleep(100);
    }
    worker.stop();
    th1.join();
  }

  /**
   * checks the worker consumer process
   * consumes a invalid message
   */
  @Test
  void workerHandlerErrorTest() throws InvocationTargetException, IllegalAccessException, InterruptedException {
    ConsumerProperties consumerProps = new ConsumerProperties();
    consumerProps.setRetries(0);
    consumerProps.setPollDurationTime(100L);

    ConsumerRecords<Object, Object> mockRecords = Mockito.mock(ConsumerRecords.class);
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    Iterator<ConsumerRecord<Object, Object>> mockRecordsIterator = new FakeIteratorTest(consumerRecord);

    Mockito.when(consumerRecord.value()).thenReturn("message");
    Mockito.when(consumerRecord.key()).thenReturn("010101");

    Mockito.when(mockRecords.iterator()).thenReturn(mockRecordsIterator);

    Mockito.when(method.invoke(ArgumentMatchers.any(),ArgumentMatchers.any()))
        .thenThrow(new SecureConsumerException("error!!!! "));

    TopicPartition topicPartition = new TopicPartition(TOPIC, 0);
    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> records = Map.of(topicPartition, List.of(consumerRecord));

    ReflectionTestUtils.setField(mockRecords, "records", records);


    Mockito.when(kafkaConsumer.poll(ArgumentMatchers.any())).thenReturn(mockRecords);
    Mockito.when(kafkaConsumer.subscription()).thenReturn(Set.of(TOPIC));
    ConsumerWorker worker = this.getWorker(consumerProps);

    Thread th1 = new Thread(worker);
    th1.start();

    while(mockRecordsIterator.hasNext()){
      Thread.sleep(100);
    }
    worker.stop();
    th1.join();

  }



  @Test
  public void workerTestAvroEncrypted() throws InvocationTargetException, IllegalAccessException, InterruptedException {
    AesCipherTool abstractCipherTool = Mockito.mock(AesCipherTool.class);
    ConsumerRecords<Object, Object> mockRecords = Mockito.mock(ConsumerRecords.class);
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    RecordHeaders headers = Mockito.mock(RecordHeaders.class);
    RecordHeader header = Mockito.mock(RecordHeader.class);
    Iterator<ConsumerRecord<Object, Object>> mockRecordsIterator = new FakeIteratorTest(consumerRecord);
    ObjetoATest object = FakeObjectFactoryTest.getObject();
    Access access = FakeObjectFactoryTest.getAccess();
    TopicPartition topicPartition = new TopicPartition(TOPIC, 0);
    ConsumerProperties consumerProps = new ConsumerProperties();

    consumerProps.setAlgorithm(KafkaConstants.AES);
    consumerProps.setRetries(2);
    consumerProps.setPollDurationTime(100L);
    consumerProps.setSecure(true);

    Mockito.when(headers.lastHeader(ArgumentMatchers.any())).thenReturn(header);
    Mockito.when(header.value()).thenReturn("idAcceso".getBytes());

    Mockito.when(consumerRecord.value()).thenReturn(object);
    Mockito.when(consumerRecord.headers()).thenReturn(headers);

    Mockito.when(mockRecords.iterator()).thenReturn(mockRecordsIterator);

    Mockito.when(method.invoke(ArgumentMatchers.any(),ArgumentMatchers.any()))
        .thenReturn(true);


    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> records = Map.of(topicPartition, List.of(consumerRecord));

    ReflectionTestUtils.setField(mockRecords, "records", records);

    Mockito.when(cipherManager.getAccesos(ArgumentMatchers.anyString()))
        .thenReturn(access);

    Mockito.when(cipherManager.cipherEntranceTool(ArgumentMatchers.anyString(), ArgumentMatchers.any(Access.class) ))
        .thenReturn(abstractCipherTool);

    Mockito.when(kafkaConsumer.poll(ArgumentMatchers.any())).thenReturn(mockRecords);
    Mockito.when(kafkaConsumer.subscription()).thenReturn(Set.of(TOPIC));
    ConsumerWorker worker = this.getWorker(consumerProps);

    Thread th1 = new Thread(worker);
    th1.start();

    while(mockRecordsIterator.hasNext()){
      Thread.sleep(100);
    }
    worker.stop();
    th1.join();

  }

  @Test
  public void workerTestAvroEncryptedError() throws InvocationTargetException, IllegalAccessException, InterruptedException {
    AesCipherTool abstractCipherTool = Mockito.mock(AesCipherTool.class);
    ConsumerRecords<Object, Object> mockRecords = Mockito.mock(ConsumerRecords.class);
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    RecordHeaders headers = Mockito.mock(RecordHeaders.class);
    RecordHeader header = Mockito.mock(RecordHeader.class);
    Iterator<ConsumerRecord<Object, Object>> mockRecordsIterator = new FakeIteratorTest(consumerRecord);
    ObjetoATest object = FakeObjectFactoryTest.getObject();
    Access access = FakeObjectFactoryTest.getAccess();
    TopicPartition topicPartition = new TopicPartition(TOPIC, 0);
    ConsumerProperties consumerProps = new ConsumerProperties();

    consumerProps.setAlgorithm(KafkaConstants.AES);
    consumerProps.setRetries(2);
    consumerProps.setPollDurationTime(100L);
    consumerProps.setSecure(true);

    Mockito.when(headers.lastHeader(ArgumentMatchers.any())).thenReturn(header);
    Mockito.when(header.value()).thenReturn("idAcceso".getBytes());

    Mockito.when(consumerRecord.value()).thenReturn(object);
    Mockito.when(consumerRecord.headers()).thenReturn(headers);

    Mockito.when(mockRecords.iterator()).thenReturn(mockRecordsIterator);

    Mockito.when(method.invoke(ArgumentMatchers.any(),ArgumentMatchers.any()))
        .thenReturn(false);


    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> records = Map.of(topicPartition, List.of(consumerRecord));

    ReflectionTestUtils.setField(mockRecords, "records", records);

    Mockito.when(cipherManager.getAccesos(ArgumentMatchers.anyString()))
        .thenReturn(access);

    Mockito.when(cipherManager.cipherEntranceTool(ArgumentMatchers.anyString(), ArgumentMatchers.any(Access.class) ))
        .thenReturn(abstractCipherTool);

    Mockito.when(kafkaConsumer.poll(ArgumentMatchers.any())).thenReturn(mockRecords);
    Mockito.when(kafkaConsumer.subscription()).thenReturn(Set.of(TOPIC));
    ConsumerWorker worker = this.getWorker(consumerProps);

    Thread th1 = new Thread(worker);
    th1.start();

    while(mockRecordsIterator.hasNext()){
      Thread.sleep(100);
    }
    worker.stop();
    th1.join();

  }

  @Test
  public void workerMethodErrorTest() throws InvocationTargetException, IllegalAccessException, InterruptedException {
    AesCipherTool abstractCipherTool = Mockito.mock(AesCipherTool.class);
    ConsumerRecords<Object, Object> mockRecords = Mockito.mock(ConsumerRecords.class);
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    RecordHeaders headers = Mockito.mock(RecordHeaders.class);
    RecordHeader header = Mockito.mock(RecordHeader.class);
    Iterator<ConsumerRecord<Object, Object>> mockRecordsIterator = new FakeIteratorTest(consumerRecord);
    ObjetoATest object = FakeObjectFactoryTest.getObject();
    Access access = FakeObjectFactoryTest.getAccess();
    TopicPartition topicPartition = new TopicPartition(TOPIC, 0);
    ConsumerProperties consumerProps = new ConsumerProperties();

    consumerProps.setAlgorithm(KafkaConstants.AES);
    consumerProps.setRetries(2);
    consumerProps.setPollDurationTime(100L);
    consumerProps.setSecure(true);

    Mockito.when(headers.lastHeader(ArgumentMatchers.any())).thenReturn(header);
    Mockito.when(header.value()).thenReturn("idAcceso".getBytes());

    Mockito.when(consumerRecord.value()).thenReturn(object);
    Mockito.when(consumerRecord.headers()).thenReturn(headers);

    Mockito.when(mockRecords.iterator()).thenReturn(mockRecordsIterator);

    Mockito.when(method.invoke(ArgumentMatchers.any(),ArgumentMatchers.any()))
        .thenThrow(InvocationTargetException.class);


    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> records = Map.of(topicPartition, List.of(consumerRecord));

    ReflectionTestUtils.setField(mockRecords, "records", records);

    Mockito.when(cipherManager.getAccesos(ArgumentMatchers.anyString()))
        .thenReturn(access);

    Mockito.when(cipherManager.cipherEntranceTool(ArgumentMatchers.anyString(), ArgumentMatchers.any(Access.class) ))
        .thenReturn(abstractCipherTool);

    Mockito.when(kafkaConsumer.poll(ArgumentMatchers.any())).thenReturn(mockRecords);
    Mockito.when(kafkaConsumer.subscription()).thenReturn(Set.of(TOPIC));

    ConsumerWorker worker = this.getWorker(consumerProps);

    Thread th1 = new Thread(worker);
    th1.start();

    while(mockRecordsIterator.hasNext()){
      Thread.sleep(100);
    }
    worker.stop();
    th1.join();
  }

  @Test
  public void workerTestMissingHeader() throws InterruptedException {
    ConsumerRecords<Object, Object> mockRecords = Mockito.mock(ConsumerRecords.class);
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    Iterator<ConsumerRecord<Object, Object>> mockRecordsIterator = new FakeIteratorTest(consumerRecord);
    TopicPartition topicPartition = new TopicPartition(TOPIC, 0);
    ConsumerProperties consumerProps = new ConsumerProperties();

    consumerProps.setAlgorithm(KafkaConstants.AES);
    consumerProps.setRetries(2);
    consumerProps.setPollDurationTime(100L);
    consumerProps.setSecure(true);

    Mockito.when(mockRecords.iterator()).thenReturn(mockRecordsIterator);

    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> records = Map.of(topicPartition, List.of(consumerRecord));

    ReflectionTestUtils.setField(mockRecords, "records", records);

    Mockito.when(kafkaConsumer.poll(ArgumentMatchers.any())).thenReturn(mockRecords);
    Mockito.when(kafkaConsumer.subscription()).thenReturn(Set.of(TOPIC));

    ConsumerWorker worker = this.getWorker(consumerProps);

    Thread th1 = new Thread(worker);
    th1.start();

    while(mockRecordsIterator.hasNext()){
      Thread.sleep(100);
    }
    worker.stop();
    th1.join();

  }

  @Test
  public void ivokeMethodErrorTest() throws InvocationTargetException, IllegalAccessException {
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    Mockito.when(method.invoke(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenThrow(InvocationTargetException.class);

    Assertions.assertThatExceptionOfType(SecureConsumerException.class).isThrownBy(()->{
      ConsumerWorker.invokeMethod(method, consumerInstance, List.of(consumerRecord));
    });
  }

  @Test
  public void updateOffsetsTest(){
    this.worker = this.getWorker(new ConsumerProperties());
    this.worker.setOffsets(new HashMap<>(Map.of(0, 100L)));
    Mockito.when(this.kafkaConsumer.position(ArgumentMatchers.any(TopicPartition.class))).thenReturn(101L);
    this.worker.updateOffsets();
    Assertions.assertThat(this.worker.getOffsets().get(0)).isEqualTo(101L);
  }

  @Test
  public void decryptNoHeaderTest(){
    ConsumerRecord<Object, Object> record = new ConsumerRecord<>("mock-test", 0, 0L, "key", "value");

    ConsumerProperties properties = new ConsumerProperties();
    properties.setSecure(true);
    this.worker = this.getWorker(properties);

    Assertions.assertThatExceptionOfType(IdAccesoNotFoundException.class).isThrownBy(()->{
      this.worker.decrypt(record);
    });

  }

  @Test
  public void decryptNoKeysTest(){
    Headers headers  = new RecordHeaders(List.of(new RecordHeader("idAcceso", "1111x".getBytes())));

    ConsumerRecord<String, String> record = new ConsumerRecord<String, String>(
        "mock-test", 0, 0L, 0L, TimestampType.NO_TIMESTAMP_TYPE, ConsumerRecord.NULL_SIZE, ConsumerRecord.NULL_SIZE,
        "key", "value", headers, Optional.of(1));

    ConsumerProperties properties = new ConsumerProperties();
    properties.setSecure(true);
    this.worker = this.getWorker(properties);

    Assertions.assertThatExceptionOfType(IdAccesoNotFoundException.class).isThrownBy(()->{
      this.worker.decrypt(record);
    });
  }


}

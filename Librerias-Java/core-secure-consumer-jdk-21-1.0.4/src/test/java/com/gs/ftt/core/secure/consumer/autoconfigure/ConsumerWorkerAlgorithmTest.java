package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.gs.ftt.streaming.common.model.ConsumerProperties;
import com.gs.ftt.streaming.common.util.LoggingConsumerHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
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

@ExtendWith(MockitoExtension.class)
public class ConsumerWorkerAlgorithmTest {

  @Test
  public void testReadMessages() throws InvocationTargetException, IllegalAccessException {

    Method method = Mockito.mock(Method.class);
    Object consumerInstance = Mockito.mock(Object.class);
    ConsumerProperties consumerProps = Mockito.mock(ConsumerProperties.class);
    CipherManager manager = Mockito.mock(CipherManager.class);

    ConsumerRecords records = Mockito.mock(ConsumerRecords.class);

    Mockito.when(consumerProps.getRetries()).thenReturn(3);
    ConsumerRecord<Object, Object> consumerRecord = Mockito.mock(ConsumerRecord.class);
    Iterator<ConsumerRecord<Object, Object>> recordsIterator = new Iterator<>() {

      public int count = 0;
      public final int max = 1;
      @Override
      public boolean hasNext() {
        if(count < max){
          return true;
        }
        return false;
      }

      @Override
      public ConsumerRecord<Object, Object> next() {
        count++;
        return consumerRecord;
      }

    };

    Mockito.when(records.iterator())
        .thenReturn(recordsIterator)
        .thenReturn(recordsIterator)
        .thenReturn(recordsIterator);

    Mockito.when(method.invoke(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenReturn(false).thenReturn(false).thenReturn(false);

    TopicPartition topicPartition = new TopicPartition("TOPICO-PRUEBA", 0);
    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> recordsPerPartition = Map.of(
        topicPartition, List.of(consumerRecord)
    );

    ReflectionTestUtils.setField(records, "records", recordsPerPartition);


    KafkaConsumer kafkaConsumer = Mockito.mock(KafkaConsumer.class);

    Mockito.when(kafkaConsumer.poll(ArgumentMatchers.any())).thenReturn(records)
        .thenReturn(records)
        .thenReturn(records)
        .thenReturn(records);

    ConsumerWorker<?,?> consumerWorker = ConsumerWorker.builder()
        .method(method)
        .consumerInstance(consumerInstance)
        .retries(consumerProps.getRetries())
        .topic(consumerProps.getTopic())
        .algorithm(consumerProps.getAlgorithm())
        .manager(manager)
        .offsets(new HashMap<>())
        .pollDurationTime(100L)
        .secure(consumerProps.getSecure())
        .kafkaConsumer(kafkaConsumer)
        .keyDeserializer(null)
        .valueDeserializer(null)
        .errorHandler(new LoggingConsumerHandler())
        .build();


    // FIRST TRY
    ReflectionTestUtils.setField(recordsIterator, "count", 1);
    consumerWorker.readMessages();
    // SECOND TRY
    ReflectionTestUtils.setField(recordsIterator, "count", 1);
    consumerWorker.readMessages();
    // THIRD TRY
    ReflectionTestUtils.setField(recordsIterator, "count", 1);
    consumerWorker.readMessages();
    // Error
    ReflectionTestUtils.setField(recordsIterator, "count", 1);
    consumerWorker.readMessages();

    Mockito.verify(kafkaConsumer, Mockito.times(4)).poll(ArgumentMatchers.any());
    Mockito.verify(kafkaConsumer, Mockito.times(1)).commitSync();
  }

}

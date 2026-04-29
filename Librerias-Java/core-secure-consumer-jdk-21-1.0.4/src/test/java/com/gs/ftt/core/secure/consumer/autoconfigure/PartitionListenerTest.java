package com.gs.ftt.core.secure.consumer.autoconfigure;

import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@ExtendWith(MockitoExtension.class)
public class PartitionListenerTest {


  @Test
  void testRevoke(){
    ConsumerWorker<String, String> consumerWorker = Mockito.mock(ConsumerWorker.class);
    Map<Integer, Long> offsets = new HashMap<>(){{
      put(1, 1L);
    }};
    Mockito.when(consumerWorker.getOffsets()).thenReturn(offsets);
    PartitionListener listener = new PartitionListener(consumerWorker);
    TopicPartition topicPartition = new TopicPartition("TP-PRUEBA-ADD", 1);
    listener.onPartitionsRevoked(List.of(topicPartition));
    Assertions.assertThat(consumerWorker.getOffsets()).isEmpty();
  }
  @Test
  void testAdd(){
    KafkaConsumer<String, String> kafkaConsumer = Mockito.mock(KafkaConsumer.class);
    ConsumerWorker<String, String> consumerWorker = Mockito.mock(ConsumerWorker.class);
    Map<Integer, Long> offsets = new HashMap<>();
    Mockito.when(consumerWorker.getOffsets()).thenReturn(offsets);
    Mockito.when(kafkaConsumer.position(ArgumentMatchers.any())).thenReturn(11L);
    Mockito.when(consumerWorker.getKafkaConsumer()).thenReturn(kafkaConsumer);
    PartitionListener listener = new PartitionListener(consumerWorker);
    TopicPartition topicPartition = new TopicPartition("TP-PRUEBA-ADD", 99);
    listener.onPartitionsAssigned(List.of(topicPartition));
    Assertions.assertThat(consumerWorker.getOffsets()).containsKey(99);
    Assertions.assertThat(consumerWorker.getOffsets().get(99)).isEqualTo(11L);
  }

}

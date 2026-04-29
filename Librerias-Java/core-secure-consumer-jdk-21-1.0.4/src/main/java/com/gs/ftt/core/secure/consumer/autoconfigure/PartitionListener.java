package com.gs.ftt.core.secure.consumer.autoconfigure;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.common.TopicPartition;

import java.util.Collection;
import java.util.Map;

@Slf4j
public class PartitionListener implements ConsumerRebalanceListener {
  private final ConsumerWorker<?, ?> consumerWorker;

  public PartitionListener(ConsumerWorker<?,?> consumerWorker) {
    this.consumerWorker = consumerWorker;
  }

  @Override
  public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
    Map<Integer, Long> offsets = this.consumerWorker.getOffsets();
    for (TopicPartition partition : partitions) {
      offsets.remove(partition.partition());
    }
    this.consumerWorker.setOffsets(offsets);

  }

  @Override
  public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
    Map<Integer, Long> offsets = this.consumerWorker.getOffsets();
    for (TopicPartition partition : partitions) {
      Long offset = this.consumerWorker.getKafkaConsumer().position(partition);
      offsets.put(partition.partition(), offset);
      log.debug("Freezing assigned partition {} at offset {}", partition, offset);
    }
    this.consumerWorker.setOffsets(offsets);
  }
}

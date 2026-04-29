package com.gs.ftt.producer.util;

import com.gs.ftt.cipher.model.Access;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.common.TopicPartition;

import java.util.Arrays;
import java.util.Collection;

@Slf4j
public class SeekToEndAtRebalance implements ConsumerRebalanceListener {

  public final Consumer<String, Access> consumer;

  public SeekToEndAtRebalance(Consumer<String, Access> consumer){
    this.consumer = consumer;
  }

  public String partitions(Collection<TopicPartition> collection){
    StringBuilder builder = new StringBuilder();

    collection.stream()
        .forEach((TopicPartition item) -> {
          builder.append(item.partition());
          builder.append(", ");
        });
    return builder.toString();
  }

  @Override
  public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
    log.info("Rebalance is happening. Partitions revoked: " + this.partitions(partitions));
  }

  @Override
  public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
    log.info("Partitions assigned: " + this.partitions(partitions));
    for (TopicPartition partition : partitions) {
      consumer.seekToEnd(Arrays.asList(partition));
      long lastOffset = consumer.position(partition);
      long updateOffset = lastOffset - 1;
      if(updateOffset < 0){
        updateOffset = 0;
      }
      consumer.seek(partition, updateOffset);
    }
  }
}

package com.gs.ftt.producer.util;

import com.gs.ftt.cipher.model.Access;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;

class SeekToEndAtRebalanceTest {

    @Test
    void onPartitionsAssigned() {
        Consumer<String, Access> consumer = Mockito.mock(Consumer.class);
        SeekToEndAtRebalance seekToEndAtRebalance= new SeekToEndAtRebalance(consumer);
        Mockito.doNothing().when(consumer).seekToEnd(ArgumentMatchers.any());
        Collection<TopicPartition> partitions= new ArrayList<>();
        partitions.add(new TopicPartition("topic", 0));
        partitions.add(new TopicPartition("topic2", 2));
        partitions.add(new TopicPartition("topic", 1));
        seekToEndAtRebalance.onPartitionsAssigned(partitions);
    }

    @Test
    void onPartitionsRevoked() {
        Consumer<String, Access> consumer = Mockito.mock(Consumer.class);
        SeekToEndAtRebalance seekToEndAtRebalance= new SeekToEndAtRebalance(consumer);
        Mockito.doNothing().when(consumer).seekToEnd(ArgumentMatchers.any());
        Collection<TopicPartition> partitions= new ArrayList<>();
        partitions.add(new TopicPartition("topic", 0));
        partitions.add(new TopicPartition("topic2", 2));
        partitions.add(new TopicPartition("topic", 1));
        seekToEndAtRebalance.onPartitionsRevoked(partitions);
    }
}
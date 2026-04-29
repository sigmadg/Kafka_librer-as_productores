package com.gs.ftt.core.secure.consumer.autoconfigure.mocks;

import com.gs.ftt.core.secure.consumer.config.Consumer;
import com.gs.ftt.core.secure.consumer.config.CustomCustomerListenerKafka;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;

import java.util.List;

@Consumer
@Slf4j
public class FakeConsumerTest {

  @FakeListenerTest
  public Boolean consumidorTopicoCifrado(String key, String message) {
		log.info("Message {}", message);
		return Boolean.TRUE;
	}

	@CustomCustomerListenerKafka(name = "fake-consumer")
  public Boolean consumidorTopicoCifradoConfigurador(String key, String message) {
		log.info("key {}", key);
		return Boolean.TRUE;
	}

	public Boolean metodoNoConsumidor(String key, String message) {
		return Boolean.TRUE;
	}

	public Boolean metodoConsumidor(List<ConsumerRecord<String, String>> records) {
		return Boolean.TRUE;
	}

}

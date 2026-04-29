package com.gs.ftt.core.secure.consumer.autoconfigure;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;

@Slf4j
public class StopWorkerListener implements ApplicationListener<ContextClosedEvent> {

  private final boolean enabled;


  private final KafkaListernersAutoconfigure kafkaConsumers;

  public StopWorkerListener(KafkaListernersAutoconfigure kafkaConsumers,
                            boolean enabled){
    this.kafkaConsumers = kafkaConsumers;
    this.enabled = enabled;
  }

  @Override
  public void onApplicationEvent(ContextClosedEvent event) {
    if (!enabled) {
      return;
    }
    log.info("Deteniendo workers");
    this.kafkaConsumers.stopWorkers();
  }
}

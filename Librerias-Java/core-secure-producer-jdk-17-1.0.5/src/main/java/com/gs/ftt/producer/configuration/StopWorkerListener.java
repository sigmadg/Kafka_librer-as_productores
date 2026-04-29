package com.gs.ftt.producer.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;

@Slf4j
public class StopWorkerListener implements ApplicationListener<ContextClosedEvent> {

  private boolean enabled;

  public StopWorkerListener(boolean enabled){
    log.debug("creating key updater task listener...");
    this.enabled = enabled;
  }

  @Override
  public void onApplicationEvent(ContextClosedEvent event) {
    if(!this.enabled){
      return;
    }
    log.debug("Stopping keys consumer task...");
    SecureProducerConfiguration.stopKeyUpdater();
  }
}

package com.gs.ftt.producer.configuration;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@lombok.Data
public class KeyTaskConfigSync {

  private boolean success = true;

  public void start() throws InterruptedException
  {
    synchronized(this)
    {
      log.info("producer thread running");

      // lockCurrentThread
      wait();

      // and waits till some other method invokes notify().
      log.info("thread unlock checking configuration state");
    }
  }

  public void finish(boolean success)throws InterruptedException
  {
    synchronized(this)
    {
      log.info("consumer task configuration finished");
      notifyAll();
      this.success = success;
    }
  }

}

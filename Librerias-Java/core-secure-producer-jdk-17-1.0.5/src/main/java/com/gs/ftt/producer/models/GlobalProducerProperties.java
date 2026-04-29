package com.gs.ftt.producer.models;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.producer.contants.CoreProducerConstants;
import com.gs.ftt.streaming.common.model.ConsumerProperties;

import java.util.ArrayList;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@lombok.Getter
@lombok.Setter
@lombok.NoArgsConstructor
public class GlobalProducerProperties {
  private boolean enabled = true;

  private boolean consumerKeysEnabled = false;

  // applicationId
  private String applicationId;

  // topico
  private String securityTopic = "TP-SEGURIDAD-V1-LLAVES-ADD";
  /**
   * pollDuration
   */
  private int initialPollDuration = CoreProducerConstants.DEFAULT_INITIAL_POLL_DURATION;
  /**
   * durationChuck
   */
  private int durationChunk = CoreProducerConstants.DEFAULT_DURATION_CHUNK;
  /**
   * pollDuration
   */
  private int pollDuration = CoreProducerConstants.DEFAULT_POLL_DURATION;
  /**
   * waitKeyUpdater
   */
  private boolean waitKeyUpdater = true;
  /**
   * enabled beans
   */
  private List<String> enabledBeans = new ArrayList<>();

  /**
   * stream consumer for key updating properties
   */
  private ConsumerProperties streamKeyUpdaterProperties;

  /**
   * global producer properties
   */
  private ProducerProperties producerProperties;

  /**
   * topic validation
   */
  private boolean topicValidationEnabled = true;

}

package com.gs.ftt.producer.models;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@lombok.Getter
@lombok.Setter
@lombok.NoArgsConstructor
public class ThreadPoolProperties {

  public static final Integer DEFAULT_INITIAL_POOL_SIZE = 10;
  public static final Integer DEFAULT_MAX_POOL_SIZE = 100;
  public static final Integer DEFAULT_QUEUE_SIZE = 100;
  public static final String DEFAULT_THREAD_PREFIX = "SecureProducer-";
  public static final Boolean DEFAULT_WAIT_TASKS_COMPLETION = true;
  public static final Integer DEFAULT_AWAIT_TERMINATION = 60;

  private Integer initialPoolSize = DEFAULT_INITIAL_POOL_SIZE;
  private Integer maxPoolSize = DEFAULT_MAX_POOL_SIZE;
  private Integer queueSize = DEFAULT_QUEUE_SIZE;
  private String threadPrefix = DEFAULT_THREAD_PREFIX;
  private Boolean waitTasksCompletion = DEFAULT_WAIT_TASKS_COMPLETION;
  private Integer awaitTermination = DEFAULT_AWAIT_TERMINATION;
}

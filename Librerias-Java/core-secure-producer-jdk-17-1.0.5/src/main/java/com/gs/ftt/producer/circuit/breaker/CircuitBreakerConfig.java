package com.gs.ftt.producer.circuit.breaker;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.producer.circuit.breaker.constants.CircuitBreakerConstants;

@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@lombok.Getter
@lombok.Setter
@lombok.NoArgsConstructor
public class  CircuitBreakerConfig {
  private Integer windowSize = CircuitBreakerConstants.DEFAULT_WINDOW_SIZE;
  private Integer threshold = CircuitBreakerConstants.DEFAULT_THRESHOLD;
  private Integer permittedHalfOpenState = CircuitBreakerConstants.DEFAULT_PERMITTED_HALF_OPEN_STATE;
  private Integer minimumNumberOfCalls = CircuitBreakerConstants.DEFAULT_MINIMUM_NUMBER_OF_CALLS;
  private Long openStateDuration = CircuitBreakerConstants.DEFAULT_OPEN_STATE_DURATION;
}

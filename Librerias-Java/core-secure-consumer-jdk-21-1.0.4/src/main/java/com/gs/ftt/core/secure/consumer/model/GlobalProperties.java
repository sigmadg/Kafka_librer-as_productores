package com.gs.ftt.core.secure.consumer.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerConfigException;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.errors.LogAndContinueExceptionHandler;

import java.util.Properties;

/**
 * The type Kafka client properties.
 */
@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@lombok.Getter
@lombok.Setter
@lombok.NoArgsConstructor
public class GlobalProperties  {
    // packageEvents
    private String packageEvents = "";
    // enabled
    private boolean enabled = true;
    // secure
    private boolean enableSecurityTable = false;
    // security topic
    private String securityTopic = KafkaConstants.DEFAULT_SECURITY_TOPIC;
    // applicationId
    private String applicationId;
    /**
     * task application id
     */
    private String taskKeyApplicationId;
    /**
     * Default consumer porperties
     */
    private ConsumerProperties defaultConsumerProperties;

    public Properties getStreamProperties() {
        Properties tableProperties = this.defaultConsumerProperties.getStreamProperties();
        if (taskKeyApplicationId == null) {
            if (this.applicationId != null){
                tableProperties.setProperty(StreamsConfig.APPLICATION_ID_CONFIG, this.applicationId);
            }
            else{
                throw new SecureConsumerConfigException("The applicationId is not set in the GlobalProperties");
            }
        }
        else{
            tableProperties.setProperty(StreamsConfig.APPLICATION_ID_CONFIG, this.taskKeyApplicationId);
        }
        tableProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        tableProperties.put(StreamsConfig.DEFAULT_DESERIALIZATION_EXCEPTION_HANDLER_CLASS_CONFIG,
                LogAndContinueExceptionHandler.class);
        tableProperties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);
        tableProperties.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 1_000_000_000);
        return  tableProperties;
    }

}

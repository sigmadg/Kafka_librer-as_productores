package com.gs.ftt.producer.mock;

import org.apache.kafka.clients.producer.ProducerInterceptor;

public class MockInterceptor implements ProducerInterceptor<Object, Object> {

    @Override
    public void configure(java.util.Map<String, ?> configs) {
        // No configuration needed for mock interceptor
    }

    @Override
    public org.apache.kafka.clients.producer.ProducerRecord<Object, Object> onSend(org.apache.kafka.clients.producer.ProducerRecord<Object, Object> record) {
        // Simply return the record without modification
        return record;
    }

    @Override
    public void close() {
        // No resources to close for mock interceptor
    }

    @Override
    public void onAcknowledgement(org.apache.kafka.clients.producer.RecordMetadata metadata, Exception exception) {
        // No action needed on acknowledgement for mock interceptor
    }
}

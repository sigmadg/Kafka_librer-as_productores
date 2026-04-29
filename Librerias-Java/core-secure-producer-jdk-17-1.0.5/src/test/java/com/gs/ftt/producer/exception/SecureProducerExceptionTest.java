package com.gs.ftt.producer.exception;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SecureProducerExceptionTest {
    @Test
    void exepcion(){
        Assertions.assertThrows(SecureProducerException.class, () -> {
            throw new SecureProducerException("test");
        });
    }

    @Test
    void exepcionCause(){
        Assertions.assertThrows(SecureProducerConfigException.class, () -> {
            throw new SecureProducerConfigException("test", new Exception("cause"));
        });
    }

}
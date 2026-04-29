package com.gs.ftt.producer.circuit.breaker.exceptions;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OpenCircuitExceptionTest {

    @Test
    void test() {
        Assertions.assertThrows(OpenCircuitException.class, () -> {
            throw new OpenCircuitException();
        });
    }
}
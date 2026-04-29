package com.gs.ftt.core.secure.consumer.autoconfigure.mocks;

import com.gs.ftt.core.secure.consumer.config.CustomCustomerListenerKafka;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@CustomCustomerListenerKafka(name = "fake-consumer")
public @interface FakeListenerTest {
}

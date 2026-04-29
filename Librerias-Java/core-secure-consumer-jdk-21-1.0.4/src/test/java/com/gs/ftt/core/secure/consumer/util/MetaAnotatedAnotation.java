package com.gs.ftt.core.secure.consumer.util;

import com.gs.ftt.core.secure.consumer.config.CustomCustomerListenerKafka;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@CustomCustomerListenerKafka(name = "prueba")
public @interface MetaAnotatedAnotation {
}

package com.gs.ftt.core.secure.consumer.util;

import com.gs.ftt.core.secure.consumer.config.CustomCustomerListenerKafka;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class GeneralUtils {

  private GeneralUtils() {
    // Empty Constructor
  }

  public static boolean isNullOrEmpty(String value) {
    return value == null || value.isEmpty() || value.isBlank();
  }

  public static CustomCustomerListenerKafka getConsumerMetadata(AnnotatedElement method){
    CustomCustomerListenerKafka kafkaImplements = method.getAnnotation(CustomCustomerListenerKafka.class);
    if(kafkaImplements != null){
      return kafkaImplements;
    }
    List<CustomCustomerListenerKafka> annotationsListener = new ArrayList<>();
    Arrays.stream(method.getAnnotations()).forEach(
        (Annotation methodAnnotation) -> {
          CustomCustomerListenerKafka instance = methodAnnotation.annotationType()
              .getAnnotation(CustomCustomerListenerKafka.class);
          if (instance != null) {
            annotationsListener.add(instance);
          }
        }
    );

    if (!annotationsListener.isEmpty()) {
      kafkaImplements = annotationsListener.get(0);
    }
    return kafkaImplements;
  }

}

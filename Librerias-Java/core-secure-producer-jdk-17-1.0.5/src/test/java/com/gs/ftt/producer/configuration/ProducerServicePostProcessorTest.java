package com.gs.ftt.producer.configuration;

import com.gs.ftt.producer.mocks.EventDtoTest;
import com.gs.ftt.producer.mocks.NewProducerServiceMock;
import com.gs.ftt.producer.mocks.ProducerServiceMock;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.stereotype.Component;


class ProducerServicePostProcessorTest {

  private ConfigurableListableBeanFactory beanFactory;

  private ProducerServicePostProcessor producerServicePostProcessor;

  private BeanDefinition beanDefinition;

  public ProducerServicePostProcessorTest(){
    this.beanFactory = Mockito.mock();
    this.producerServicePostProcessor = new ProducerServicePostProcessor();
    this.beanDefinition = Mockito.mock();
  }


  @Test
  void manuallyAddedDependsOnTest() {

    String[] clases = new String[]{ProducerServiceMock.class.getName()};

    Mockito.when(this.beanFactory.getBeanNamesForAnnotation(Component.class)).thenReturn(
        clases
    );

    Mockito.when(this.beanDefinition.getBeanClassName())
          .thenReturn(ProducerServiceMock.class.getCanonicalName());

    Mockito.when(this.beanFactory.getBeanDefinition(ArgumentMatchers.anyString()))
        .thenReturn(this.beanDefinition);

    Assertions.assertThatNoException().isThrownBy(()->
      producerServicePostProcessor.postProcessBeanFactory(this.beanFactory)
    );
  }

  @Test
  void notAddedDependsOnTest() {

    String[] clases = new String[]{NewProducerServiceMock.class.getName()};

    Mockito.when(this.beanFactory.getBeanNamesForAnnotation(Component.class)).thenReturn(
        clases
    );

    Mockito.when(this.beanDefinition.getBeanClassName())
          .thenReturn(NewProducerServiceMock.class.getCanonicalName());

    Mockito.when(this.beanFactory.getBeanDefinition(ArgumentMatchers.anyString()))
        .thenReturn(this.beanDefinition);

    Assertions.assertThatNoException().isThrownBy(()->
      producerServicePostProcessor.postProcessBeanFactory(this.beanFactory)
    );
  }

  @Test
  void classNotFoundTest() {
    String fakeName = "fakeName";
    String[] clases = new String[]{fakeName};

    Mockito.when(this.beanFactory.getBeanNamesForAnnotation(Component.class)).thenReturn(
        clases
    );

    Mockito.when(this.beanDefinition.getBeanClassName())
          .thenReturn(fakeName);

    Mockito.when(this.beanFactory.getBeanDefinition(ArgumentMatchers.anyString()))
        .thenReturn(this.beanDefinition);

    Assertions.assertThatNoException().isThrownBy(()->
      producerServicePostProcessor.postProcessBeanFactory(this.beanFactory)
    );
  }

  @Test
  void springBootClassTest() {

    String[] clases = new String[]{JacksonAutoConfiguration.class.getName()};

    Mockito.when(this.beanFactory.getBeanNamesForAnnotation(Component.class)).thenReturn(
        clases
    );

    Mockito.when(this.beanDefinition.getBeanClassName())
          .thenReturn(JacksonAutoConfiguration.class.getCanonicalName());

    Mockito.when(this.beanFactory.getBeanDefinition(ArgumentMatchers.anyString()))
        .thenReturn(this.beanDefinition);

    Assertions.assertThatNoException().isThrownBy(()->
      producerServicePostProcessor.postProcessBeanFactory(this.beanFactory)
    );
  }

  @Test
  void ignorableClass() {

    String[] clases = new String[]{EventDtoTest.class.getName()};

    Mockito.when(this.beanFactory.getBeanNamesForAnnotation(Component.class)).thenReturn(
        clases
    );

    Mockito.when(this.beanDefinition.getBeanClassName())
          .thenReturn(EventDtoTest.class.getCanonicalName());

    Mockito.when(this.beanFactory.getBeanDefinition(ArgumentMatchers.anyString()))
        .thenReturn(this.beanDefinition);

    Assertions.assertThatNoException().isThrownBy(()->
      producerServicePostProcessor.postProcessBeanFactory(this.beanFactory)
    );
  }

}

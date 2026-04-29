package com.gs.ftt.producer.configuration;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.core.io.JsonEOFException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.ftt.producer.circuit.breaker.ProducerCircuitBreaker;
import com.gs.ftt.producer.mock.ExtendSpecificRecord;
import com.gs.ftt.producer.models.ErrorHandler;
import com.gs.ftt.producer.models.SuccessHandler;
import com.gs.ftt.producer.util.HandlerCallBack;
import com.gs.ftt.streaming.common.model.TransaccionAvro;
import com.gs.ftt.streaming.common.model.TransactionAvro;
import org.apache.avro.AvroTypeException;
import org.apache.avro.SchemaParseException;
import org.apache.commons.lang.SerializationException;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.errors.AuthorizerNotReadyException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class SecurePublicationTaskTest {

  @MockBean
  private KafkaProducer<String, Object> genericProducer;
  @MockBean
  private SuccessHandler<String, Object> genericSuccessHandler;

  @MockBean
  private KafkaProducer<String, String> producer;
  @MockBean
  private ErrorHandler<String> errorHandler;
  @MockBean
  private SuccessHandler<String, String> successHandler;
  @MockBean
  private ObjectMapper mapper;
  @MockBean
  private ProducerCircuitBreaker circuitBreaker;

  private SecurePublicationTask<String, String> securePublicationTask;

  private final String topic = "TP-TEST";

  public SecurePublicationTaskTest() {
    this.producer = Mockito.mock();
    this.errorHandler = Mockito.mock();
    this.mapper = Mockito.mock();
    this.circuitBreaker = Mockito.mock();
    this.securePublicationTask = new SecurePublicationTask<String, String>(producer, topic, successHandler
        ,errorHandler
        ,"key"
        , "value"
        , circuitBreaker
        ,"folio", true);
  }

  @Test
  void runTest() {

    Mockito.when(this.circuitBreaker.isOpen()).thenReturn(false);
    //Mockito.atLeastOnce().verify(this.errorHandler);
    Assertions.assertThatNoException().isThrownBy(()->
        securePublicationTask.run()
    );
    Mockito.verify(this.errorHandler, Mockito.times(0))
        .handle(
            ArgumentMatchers.any(),
            ArgumentMatchers.any(), ArgumentMatchers.any(),
            ArgumentMatchers.any(), ArgumentMatchers.any()
        );
    Mockito.verify(this.producer, Mockito.times(1))
        .send(ArgumentMatchers.any(), ArgumentMatchers.any());
  }

  @Test
  void runOpenTest() {

    Mockito.when(this.circuitBreaker.isOpen()).thenReturn(true);
    //Mockito.atLeastOnce().verify(this.errorHandler);
    Assertions.assertThatNoException().isThrownBy(()->
        securePublicationTask.run()
    );
    Mockito.verify(this.errorHandler, Mockito.times(1))
        .handle(
            ArgumentMatchers.any(),
            ArgumentMatchers.any(), ArgumentMatchers.any(),
            ArgumentMatchers.any(), ArgumentMatchers.any()
        );
    Mockito.verify(this.producer, Mockito.times(0))
        .send(ArgumentMatchers.any(), ArgumentMatchers.any());
  }

  @Test
  void sendMessageCopyErrorTest() {
    Assertions.assertThatNoException().isThrownBy(()->
        this.securePublicationTask.send("", null)
    );

  }

  @Test
  void sendAvroTypeExceptionTest() {
    Mockito.when(this.producer.send(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenThrow(AvroTypeException.class);

    try (MockedConstruction<HandlerCallBack> handlerCallback = Mockito.mockConstruction(
        HandlerCallBack.class)
    ) {
      this.securePublicationTask.send("", "");
      Assertions.assertThat(handlerCallback.constructed().size()).isEqualTo(1);
    }
  }

  @Test
  void sendSchemaParseExceptionTest() {
    Mockito.when(this.producer.send(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenThrow(SchemaParseException.class);

    try (MockedConstruction<HandlerCallBack> handlerCallback = Mockito.mockConstruction(
        HandlerCallBack.class)
    ) {
      this.securePublicationTask.send("", "");
      Assertions.assertThat(handlerCallback.constructed().size()).isEqualTo(1);
    }
  }

  @Test
  void sendSerializationExceptionTest() {
    Mockito.when(this.producer.send(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenThrow(SerializationException.class);

    try (MockedConstruction<HandlerCallBack> handlerCallback = Mockito.mockConstruction(
        HandlerCallBack.class)
    ) {
      this.securePublicationTask.send("", "");
      Assertions.assertThat(handlerCallback.constructed().size()).isEqualTo(1);
    }
  }

  @Test
  void sendRetriableExceptionTest() {
    Mockito.when(this.producer.send(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenThrow(AuthorizerNotReadyException.class);

    try (MockedConstruction<HandlerCallBack> handlerCallback = Mockito.mockConstruction(
        HandlerCallBack.class)
    ) {
      this.securePublicationTask.send("", "");
      Assertions.assertThat(handlerCallback.constructed().size()).isEqualTo(1);
    }
  }

  @Test
  void sendKafkaExceptionTest() {
    Mockito.when(this.producer.send(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenThrow(KafkaException.class);

    try (MockedConstruction<HandlerCallBack> handlerCallback = Mockito.mockConstruction(
        HandlerCallBack.class)
    ) {
      this.securePublicationTask.send("", "");
      Assertions.assertThat(handlerCallback.constructed().size()).isEqualTo(1);
    }
  }

  @Test
  void sendRuntimeExceptionTest() {
    Mockito.when(this.producer.send(ArgumentMatchers.any(), ArgumentMatchers.any()))
        .thenThrow(RuntimeException.class);

    try (MockedConstruction<HandlerCallBack> handlerCallback = Mockito.mockConstruction(
        HandlerCallBack.class)
    ) {
      this.securePublicationTask.send("", "");
      Assertions.assertThat(handlerCallback.constructed().size()).isEqualTo(1);
    }
  }

  @Test
  void testRun() {
    TransaccionAvro value = this.getTransaccionEs();

    String folio = "1";
    boolean immutable = true;
    SecurePublicationTask<String, Object> task = new SecurePublicationTask<>(genericProducer,
        topic,
        genericSuccessHandler,
        errorHandler, "", value, circuitBreaker, folio, immutable);

    task.run();

  }

  @Test
  void sendAndThrow() {


  }

  @Test
  public void testCopyError() throws IOException {
    TransactionAvro original = new TransactionAvro();
    ObjectMapper objectMapper = Mockito.mock(ObjectMapper.class);
    Mockito.doThrow(JsonEOFException.class)
        .when(objectMapper).readValue(
            ArgumentMatchers.any(String.class),
            ArgumentMatchers.any(Class.class)
        );

    TransactionAvro copy = SecurePublicationTask.copy(objectMapper, original);
    Assertions.assertThat(copy)
        .usingRecursiveAssertion()
        .isEqualTo(original);
    Assertions.assertThat(System.identityHashCode(copy.getId()))
        .isEqualTo(System.identityHashCode(original.getId()));
  }

  private TransaccionAvro getTransaccionEs(){
    TransaccionAvro originalEs = new TransaccionAvro();
    originalEs.setId("Id");
    originalEs.setFechaHora("FechaHora");
    originalEs.setNombre("Nombre");
    originalEs.setAccion("Accion");
    originalEs.setFechaInicioProceso("FechaInicioProceso");
    originalEs.setFechaFinProceso("FechaFinProceso");
    return originalEs;
  }

  private TransactionAvro getTransaccionEn(){
    TransactionAvro transaccionEn = new TransactionAvro();
    transaccionEn.setId("id");
    transaccionEn.setDateTime("datetime");
    transaccionEn.setName("name");
    transaccionEn.setAction("action");
    transaccionEn.setProcessStartDate("processstartdate");
    transaccionEn.setProcessEndDate("processenddate");
    return transaccionEn;
  }

  @Test
  public void testCopyAvro(){

    ObjectMapper mapper = new ObjectMapper();

    TransactionAvro original = this.getTransaccionEn();

    TransaccionAvro originalEs = this.getTransaccionEs();

    TransactionAvro copy = SecurePublicationTask.copy(mapper, original);
    TransaccionAvro copyEs = SecurePublicationTask.copy(mapper, originalEs);

    Assertions.assertThat(copy)
        .usingRecursiveAssertion()
        .isEqualTo(original);

    Assertions.assertThat(System.identityHashCode(copy.getId()))
        .isNotEqualTo(System.identityHashCode(original.getId()));


    Assertions.assertThat(copyEs)
        .usingRecursiveAssertion()
        .isEqualTo(originalEs);

    Assertions.assertThat(System.identityHashCode(copyEs.getId()))
        .isNotEqualTo(System.identityHashCode(originalEs.getId()));
  }

  @Test
  public void testCopySpecificRecordInherited(){

    ObjectMapper mapper = new ObjectMapper();

    ExtendSpecificRecord original = new ExtendSpecificRecord();
    ExtendSpecificRecord copy = SecurePublicationTask.copy(mapper, original);

    Assertions.assertThat(copy)
        .usingRecursiveAssertion()
        .isEqualTo(original);

    Assertions.assertThat(System.identityHashCode(copy))
        .isNotEqualTo(System.identityHashCode(original));
  }


}
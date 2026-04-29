package com.gs.ftt.producer.interceptors;

import com.gs.ftt.producer.models.ProducerProperties;
import com.gs.ftt.streaming.common.model.AvroEvent;
import com.gs.ftt.streaming.common.model.Event;
import com.gs.ftt.streaming.common.model.EventAvro;
import com.gs.ftt.streaming.common.model.Transaccion;
import com.gs.ftt.streaming.common.model.TransaccionAvro;
import com.gs.ftt.streaming.common.model.TransactionAvro;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

@Slf4j
public class TransactionInterceptor implements ProducerInterceptor<Object, Object> {

  private ProducerProperties producerProperties;

  public TransactionInterceptor(ProducerProperties producerProperties) {
    this.producerProperties = producerProperties;
  }

  @Override
  public ProducerRecord<Object, Object> onSend(ProducerRecord<Object, Object> producerRecord) {

    Object value = producerRecord.value();


    TimeZone tz = TimeZone.getTimeZone("UTC");
    DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.sss'Z'");
    df.setTimeZone(tz);
    String fechaHora = df.format(new Date());

    if(Event.class.isAssignableFrom(value.getClass())){
      Transaccion transaccion = ((Event) value).getTransaccion();
      transaccion.setFechaHora(fechaHora);
      transaccion.setNombre(this.producerProperties.getName());
      transaccion.setAccion(this.producerProperties.getAction());
    }

    if(AvroEvent.class.isAssignableFrom(value.getClass())){
      TransaccionAvro transaccion = ((AvroEvent) value).getTransaccion();
      transaccion.setFechaHora(fechaHora);
      transaccion.setNombre(this.producerProperties.getName());
      transaccion.setAccion(this.producerProperties.getAction());
    }

    if(EventAvro.class.isAssignableFrom(value.getClass())){
      TransactionAvro transaccion = ((EventAvro) value).getTransaction();
      transaccion.setDateTime(fechaHora);
      transaccion.setName(this.producerProperties.getName());
      transaccion.setAction(this.producerProperties.getAction());
    }

    return
        new ProducerRecord<>(producerRecord.topic(), producerRecord.key(), value);
  }

  @Override
  public void onAcknowledgement(RecordMetadata metadata, Exception exception) {
    // onAcknowledgement
  }

  @Override
  public void close() {
    // close
  }

  @Override
  public void configure(Map<String, ?> configs) {
    // configure
  }
}

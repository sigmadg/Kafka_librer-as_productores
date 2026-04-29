package com.gs.ftt.streaming.common.serialization;

import com.gs.ftt.streaming.common.constant.KafkaConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.Conversions;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

@Slf4j
public class AvroSerializer<T extends SpecificRecordBase> implements Serializer<T> {

  private static final Logger LOGGER = LoggerFactory.getLogger(AvroSerializer.class);

  @Override
  public void close() {
    // No-op
  }

  @Override
  public void configure(Map<String, ?> arg0, boolean arg1) {
    // No-op
  }

  @Override
  public byte[] serialize(String topic, T data) {
    if(KafkaConstants.NO_KEYS_FLAG.equals(String.valueOf(data))){
      throw new SerializationException(KafkaConstants.NO_KEYS_MESSAGE);
    }

    if(data == null){
      return new byte[]{};
    }
    GenericData genericData = new GenericData();
    genericData.addLogicalTypeConversion(new Conversions.DecimalConversion());

    LOGGER.debug("data='{}'", data);
    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
    BinaryEncoder binaryEncoder = EncoderFactory.get().binaryEncoder(byteArrayOutputStream, null);
    DatumWriter<GenericRecord> datumWriter = new GenericDatumWriter<>(data.getSchema(), genericData);

    try{
      datumWriter.write(data, binaryEncoder);
      byteArrayOutputStream.close();
    }
    catch (IOException ex) {
      throw new SerializationException(
          "Can't serialize data='" + data + "' for topic='" + topic + "'", ex);
    }
    finally {
      this.closeEncoder(binaryEncoder, byteArrayOutputStream, data, topic);
    }
    return byteArrayOutputStream.toByteArray();
  }

  private void closeEncoder(BinaryEncoder binaryEncoder, ByteArrayOutputStream byteArrayOutputStream,
                           T data, String topic){
    try{
      binaryEncoder.flush();
      byteArrayOutputStream.close();
    }
    catch (IOException e){
      log.info("Inconvenient deserializing {}",  String.valueOf(e));
      throw new SerializationException(
          "Can't serialize data='" + data + "' for topic='" + topic + "'", e);
    }
  }

}

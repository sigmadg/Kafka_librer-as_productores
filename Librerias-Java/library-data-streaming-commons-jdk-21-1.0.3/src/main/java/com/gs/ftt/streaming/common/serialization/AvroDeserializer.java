package com.gs.ftt.streaming.common.serialization;

import lombok.extern.slf4j.Slf4j;
import org.apache.avro.Conversions;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericContainer;
import org.apache.avro.io.DatumReader;
import org.apache.avro.io.Decoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificData;
import org.apache.avro.specific.SpecificDatumReader;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Map;

@Slf4j
public class AvroDeserializer<T extends SpecificRecordBase> implements Deserializer<T> {

  private static final Logger LOGGER = LoggerFactory.getLogger(AvroDeserializer.class);

  protected final Class<T> targetType;
  protected final Schema schema;

  public AvroDeserializer(Class<T> targetType) {
    this.targetType = targetType;
    this.schema = getDatumInstance().getSchema();
  }

  private GenericContainer getDatumInstance() {
    try{
      return this.targetType.getConstructor().newInstance();
    }
    catch (NoSuchMethodException| IllegalAccessException|
           InvocationTargetException| InstantiationException e){
      throw new RuntimeException(e);
    }
  }

  @Override
  public void close() {
    // No-op
  }

  @Override
  public void configure(Map<String, ?> arg0, boolean arg1) {
    // No-op
  }

  @Override
  public T deserialize(String topic, byte[] data) {
    try {
      T result = null;

      if (data != null) {
        SpecificData specificData = new SpecificData();
        specificData.addLogicalTypeConversion(new Conversions.DecimalConversion());
        DatumReader<T> datumReader =
            new SpecificDatumReader<>(schema, schema, specificData);
        Decoder decoder = DecoderFactory.get().binaryDecoder(data, null);

        result = (T) datumReader.read(null, decoder);

        LOGGER.debug("deserialized data='{}'", result);
      }
      return result;
    }
    catch (IOException e) {
      log.info("Inconvenient deserializing {}",  String.valueOf(e));
      throw new SerializationException(
          "Can't deserialize data '" + Arrays.toString(data) + "' from topic '" + topic + "'", e);
    }
  }
}

package com.gs.ftt.producer.mock;

import lombok.Getter;
import lombok.Setter;
import org.apache.avro.Schema;
import org.apache.avro.specific.SpecificRecordBase;

@Setter
@Getter
public class ExtendSpecificRecord extends SpecificRecordBase {


  private String field;

  @Override
  public Schema getSchema() {
    Schema.Parser parser = new Schema.Parser();
    return parser.parse("{\"type\": \"record\", \"name\": \"GenericRecord\", \"namespace\": \"com.example\", \"fields\": [{\"name\": \"field\", \"type\": \"string\"}]}");
  }



  @Override
  public Object get(int field) {
    return null;
  }

  @Override
  public void put(int field, Object value) {

  }

  @Override
  public String toString() {
    return "{\"field\":\"value\"}";
  }
}

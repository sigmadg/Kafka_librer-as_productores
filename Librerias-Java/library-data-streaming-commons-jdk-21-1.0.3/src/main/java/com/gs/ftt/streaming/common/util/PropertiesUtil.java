package com.gs.ftt.streaming.common.util;

import java.util.Properties;

public class PropertiesUtil {

  private PropertiesUtil(){
    // Empty constructor
  }

  public static void putIfNotNull(Properties properties, String name, Object value) {
    if (value != null) {
      properties.put(name, value);
    }
  }

}

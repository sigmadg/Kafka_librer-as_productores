package com.gs.ftt.streaming.common.constant;

import java.util.regex.Pattern;

public class StringProperties {
  public static final Pattern NULL_STRING_REGEX = Pattern.compile("^null$");
  private StringProperties(){
    // empty
  }
}

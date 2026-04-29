package com.gs.ftt.streaming.common.util;


import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
public class ConfigInheritenceTool {

  private ConfigInheritenceTool(){
    // Empty constructor
  }

  public static boolean isPrimitive(Class<?> clazz) {
    // Check if the class is primitive
    if (clazz.isPrimitive()) {
      return true;
    }

    // Check if the class is a wrapper class
    return clazz == Integer.class ||
        clazz == Long.class ||
        clazz == Double.class ||
        clazz == Float.class ||
        clazz == Boolean.class ||
        clazz == Character.class ||
        clazz == Byte.class ||
        clazz == Short.class ||
        clazz == String.class ||
        clazz == Class.class ||
        clazz == Void.TYPE;
  }

  public static String customStringValue(Object value) {
    if (value == null || "null".equals(value)) {
      return null;
    }
    if (value.getClass() == Class.class) {
      return ((Class)  value).getCanonicalName();
    }
    return String.valueOf(value);
  }

  /**
   * Get fields from class including parent classes
   * @param clazz
   * @return
   */
  public static List<Field> getAllFields(Class<?> clazz) {
    List<Field> allFields = new ArrayList<>();

    Class<?> currentClass = clazz;
    while (currentClass != null) {
      Field[] declaredFields = currentClass.getDeclaredFields();
      for (Field field : declaredFields) {
        allFields.add(field);
      }
      currentClass = currentClass.getSuperclass();
    }

    return allFields;
  }

  public static String cammelToKebab(String camelCase) {
    return Pattern.compile("([a-z0-9])([A-Z])")
        .matcher(camelCase)
        .replaceAll("$1-$2")
        .toLowerCase();
  }

  public static Object toHashMap(Object object) {
    if(object == null){
      return null;
    }
    Class<?> objectClass = object.getClass();
    if (objectClass == String.class) {
      return object;
    }
    if(List.class.isAssignableFrom(objectClass)){
      List<Object> auxList = new ArrayList<>();
      for (Object item : (List<Object>) object) {
        auxList.add(toHashMap(item));
      }
      return auxList;
    }

    Map<String, Object> map = new HashMap<>();
    Field[] declaredFields = object.getClass().getDeclaredFields();
    for (Field field : declaredFields) {
      String fieldName = ConfigInheritenceTool.cammelToKebab(field.getName());
      map.put(fieldName,
          ConfigInheritenceTool.toHashMap(ConfigInheritenceTool.getList(field, object, fieldName))
      );
    }
    return map;
  }

  public static Object getList(Field field, Object object, String fieldName) {
    field.setAccessible(true);
    try{
      return ConfigInheritenceTool.toHashMap(field.get(object));

    }
    catch (IllegalAccessException exception){
      log.info("Unable to inherit from branch {}, {}", fieldName, ErrorUtil.getCause(exception));
    }
    return null;
  }

  public static void fillEmpty(Object defaultValues, Map<String, Object> definedValues) {
    List<Field> fields = ConfigInheritenceTool.getAllFields(defaultValues.getClass());
    for (Field field : fields) {
      Class<?> fieldClass = field.getType();
      if(Modifier.isFinal(field.getModifiers()) || fieldClass == Object.class ) {
        continue;
      }
      String fieldName = ConfigInheritenceTool.cammelToKebab(field.getName());
      if(definedValues.containsKey(fieldName) && !fieldClass.isAssignableFrom(Map.class)){
        // skip field
        continue;
      }
      field.setAccessible(true);
      Object value = null;
      try {
        value = field.get(defaultValues);
      }
      catch (IllegalAccessException exception){
        log.info("Unable to inherit from branch {}, {}", fieldName, ErrorUtil.getCause(exception));
      }

      if(value == null){
        continue;
      }

      if (fieldClass.isAssignableFrom(List.class) ) {
        Object parentValue = ConfigInheritenceTool.getList(field, defaultValues, fieldName);
        List<Object> original = (List<Object>) definedValues.get(fieldName);
        if(original == null){
          // Replace originals
          definedValues.put(fieldName, parentValue);
        }
        else{
          // Merge
          original.addAll((List<Object>)parentValue);
        }
      }
      else if (fieldClass.isAssignableFrom(Map.class) ) {
        Map<String, String> definedValuesMap =  (Map<String, String>)  definedValues.getOrDefault(fieldName, new HashMap<>());
        for(Map.Entry<String, String> defaultValuesMap: ((Map<String, String>) value).entrySet()){
          definedValuesMap.putIfAbsent(defaultValuesMap.getKey(), defaultValuesMap.getValue());
        }
        definedValues.put(fieldName, definedValuesMap);
      }
      else if (isPrimitive(fieldClass) ) {
        log.debug("Setting value {} {}", fieldName, field);
        definedValues.put(fieldName, customStringValue(value));
      }
      else{
        log.debug("Replace class {}", fieldClass);
        Map<String, Object> nestedValues = null;
        if (definedValues.containsKey(field.getName())) {
          nestedValues = (Map<String, Object>) definedValues.get(fieldName);
        }
        else{
          nestedValues = new HashMap<>();
        }

        ConfigInheritenceTool.fillEmpty(value, nestedValues);
      }
    }
  }

}

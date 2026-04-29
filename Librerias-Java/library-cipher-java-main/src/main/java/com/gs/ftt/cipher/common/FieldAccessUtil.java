package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.exception.CryptoException;
import com.gs.ftt.cipher.exception.FieldAccessError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * FieldAccessUtil
 *
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: FieldAccessUtil
 */
@Slf4j
public final class FieldAccessUtil {

  /**
   * FieldAccessUtil
   *
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: FieldAccessUtil
   */
  private FieldAccessUtil() {
    // private constructor
  }

  /**
   * reflexionExceptionTreatment
   *
   * @param callback
   * @param fieldName
   * @param methodName
   * @return
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: reflexionExceptionTreatment
   */
  public static Object reflexionExceptionTreatment(
          ReflexionMethodInvoke<Object> callback, String fieldName, String methodName
  ) {
    log.debug("field not accessible through getter {}", methodName);
    try {
      return callback.apply();
    }
    catch (FieldAccessError exception) {
      log.error("Error al acceder al campo {}", exception.getMessage());
      Exception cause = exception.getCause();
      Class<?> causeType = null;
      if (cause != null) {
        causeType = cause.getClass();
      }
      if (causeType == NoSuchMethodException.class) {
        String detail = "No se encontró el getter del campo " + fieldName;
        log.error(detail);
        throw new CryptoException(detail);
      }
      else if (causeType == InvocationTargetException.class) {
        String detail = "Error al ejecutar el getter del campo " + fieldName + "{}";
        log.error(detail, cause);
        throw new CryptoException(detail);
      }
      else if (causeType == IllegalAccessException.class) {
        String detail = "El getter del campo " + fieldName + " no es accesible : {}";
        log.error(detail, cause);
        throw new CryptoException(detail);
      }
      else {
        throw new CryptoException(exception.getMessage());
      }
    }
  }

  private static void validateMethod(Method setter, Object object, String fieldName) {
    if (!setter.canAccess(object)) {
      String detail = "El getter/setter del campo " + fieldName + " no es accesible";
      log.error(detail);
      throw new CryptoException(detail);
    }
  }

  private static Object invokeSetter(Object object, String encrypted, String fieldSetterName, String fieldName) {
    try {
      Method setter = FieldAccessUtil.searchMethods(object, fieldSetterName, new Class[][]{{String.class},
              {CharSequence.class}});
      if (setter == null) {
        throw new FieldAccessError("No se encontró el setter");
      }
      FieldAccessUtil.validateMethod(setter, object, fieldName);

      return setter.invoke(object, encrypted);
    }
    catch (InvocationTargetException | IllegalAccessException e) {
      throw new FieldAccessError(e);
    }
  }

  /**
   * setField
   *
   * @param field
   * @param object
   * @param encrypted
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: setField
   */
  public static void setField(Member field, Object object, String encrypted) {
    String fieldName = field.getName();
    String fieldSetterName = "set"
            + String.valueOf(fieldName.charAt(0)).toUpperCase(Locale.ROOT)
            + fieldName.substring(1);

    ReflexionMethodInvoke<Object> function = () ->
            FieldAccessUtil.invokeSetter(object, encrypted, fieldSetterName, fieldName);

    reflexionExceptionTreatment(function, fieldName, fieldSetterName);
  }

  private static Method searchMethods(Object object, String name, Class<?>[][] clazzes) {
    Method[] methods = object.getClass().getDeclaredMethods();
    Method res = null;

    for (Method m : methods) {
      for (Class<?>[] parameters : clazzes) {
        if (m.getName().equals(name)
                && FieldAccessUtil.arrayContentsEq(parameters, m.getParameterTypes())
                && (res == null || res.getReturnType().isAssignableFrom(m.getReturnType()))) {
          res = m;
        }
      }
    }
    return res;
  }


  private static boolean arrayContentsEq(Object[] a1, Object[] a2) {
    if (FieldAccessUtil.checkBothEmpty(a1, a2)) {
      return true;
    }
    if (a1.length != a2.length) {
      return false;
    }
    return compareElements(a1, a2);
  }

  private static boolean compareElements(Object[] a1, Object[] a2) {
    for (int i = 0; i < a1.length; i++) {
      if (a1[i] != a2[i]) {
        return false;
      }
    }
    return true;
  }


  private static boolean checkBothEmpty(Object[] a1, Object[] a2) {
    return ArrayUtils.isEmpty(a1) && ArrayUtils.isEmpty(a2);
  }


  /**
   * getFieldValue
   *
   * @param field
   * @param object
   * @return
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: getFieldValue
   */
  public static Object getFieldValue(Member field, Object object) {
    String fieldName = field.getName();
    String fieldGetterName = "get"
            + String.valueOf(fieldName.charAt(0)).toUpperCase(Locale.ROOT)
            + fieldName.substring(1);

    ReflexionMethodInvoke<Object> callback = () -> {
      try {
        Method getter = object.getClass().getDeclaredMethod(fieldGetterName);
        FieldAccessUtil.validateMethod(getter, object, fieldName);
        return getter.invoke(object);
      }
      catch (InvocationTargetException | IllegalAccessException | NoSuchMethodException e) {
        throw new FieldAccessError(e);
      }
    };
    return reflexionExceptionTreatment(callback, fieldName, fieldGetterName);
  }

}

package com.gs.ftt.producer.mocks;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @author Yorbin Nuñez Martinez
 */
public class PojoTest {


  public static <T> T map(T pojo) {
    Class<?> claseTest = pojo.getClass();
    try {
      Field[] atributos = claseTest.getDeclaredFields();
      Method[] methods = claseTest.getDeclaredMethods();
      for (Method method : methods) {
        if (method.getName().equals("toString")) {
          Method metodoToString;
          metodoToString = claseTest.getDeclaredMethod("toString", null);
          metodoToString.invoke(pojo, null);
        }
      }
      for (Field attr : atributos) {

        Method metodoGet;
        Method metodoSet;
        String nombreField = attr.getName();
        Class<?> tipoAttr = attr.getType();
        String tipoClase = tipoAttr.getTypeName();
        String nombreMetodoSet = creaMetodo(nombreField, "set");
        String nombreMetdooGet = creaMetodo(nombreField, "get");
        metodoGet = claseTest.getDeclaredMethod(nombreMetdooGet, null);
        Object valor = null;
        valor = metodoGet.invoke(pojo, null);


        metodoSet = claseTest.getDeclaredMethod(nombreMetodoSet, tipoAttr);
        metodoSet.invoke(pojo, valor);


      }
    } catch (InvocationTargetException | IllegalAccessException | NoSuchMethodException e) {

    }

    return pojo;
  }

  public static <T> T mapClass(Class clase) {
    Class<?> claseTest = clase;
    Object pojo = null;

    try {
      pojo = claseTest.getDeclaredConstructor().newInstance();
      Field[] atributos = claseTest.getDeclaredFields();
      Method[] methods = claseTest.getDeclaredMethods();
      for (Method method : methods) {
        if (method.getName().equals("toString")) {
          Method metodoToString;
          metodoToString = claseTest.getDeclaredMethod("toString", null);
          metodoToString.invoke(pojo, null);
        }
      }
      for (Field attr : atributos) {

        Method metodoGet;
        Method metodoSet;
        String nombreField = attr.getName();
        Class<?> tipoAttr = attr.getType();
        String tipoClase = tipoAttr.getTypeName();
        String tipoDato = attr.getType().getSimpleName();
        String nombreMetodoSet = creaMetodo(nombreField, "set");
        String nombreMetdooGet = creaMetodo(nombreField, "get");
        metodoGet = claseTest.getDeclaredMethod(nombreMetdooGet, null);
        Object valor = generarValorDefault(tipoDato);

        if (!tipoClase.contains("java")) {
          valor = mapClass(attr.getType());
        }
        metodoSet = claseTest.getDeclaredMethod(nombreMetodoSet, tipoAttr);
        metodoSet.invoke(pojo, valor);
        valor = metodoGet.invoke(pojo, null);

      }
    } catch (InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {

    } catch (InstantiationException e) {
      throw new RuntimeException(e);
    }
    return (T) pojo;

  }

  private static Object generarValorDefault(String tipo) {
    Object result = null;
    switch (tipo) {
      case "Long":
        result = 1L;
        break;
      case "Integer":
        result = 1;
        break;
      case "String":
        result = "test";
        break;
      case "Double":
        result = 100.0;
        break;
      default:
        result = null;
    }
    return result;
  }

  private static String creaMetodo(String campo, String tipo) {
    String in = campo.substring(0, 1).toUpperCase();
    String resto = campo.substring(1, campo.length());
    return tipo + in + resto;
  }


}

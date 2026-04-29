package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.algorithms.enums.Algorithm;
import com.gs.ftt.cipher.annotations.Encrypted;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

import java.lang.reflect.Field;
import java.util.List;

/**
 * AbstractCipherTool
 *
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - mayo 2024
 * @version: V1.0.0.1
 * @description: AbstractCipherTool
 */
@Slf4j
public abstract class AbstractMultiCipherTool {

  protected ManagerFactoryCipher managerFactoryCipher;


  /**
   * encrypt
   *
   * @param dto
   * @param <T>
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2024
   * @version: V1.0.0.1
   * @description: encrypt
   */
  public abstract <T> void encrypt(T dto);

  /**
   * decrypt
   *
   * @param dto
   * @param <T>
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2024
   * @version: V1.0.0.1
   * @description: decrypt
   */
  public abstract <T> void decrypt(T dto);

  /**
   * validateType
   *
   * @param dto
   * @param field
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2024
   * @version: V1.0.0.1
   * @description: validateType
   */
  protected void validateType(Object dto, Field field) {
    Class<?> clazz = field.getType();
    boolean isEncrypted = field.isAnnotationPresent(Encrypted.class);
    ObjectCipher cipher = null;

    try {
      if (!isEncrypted) {
        return;
      }

      Encrypted annotation = field.getAnnotation(Encrypted.class);
      Algorithm algorithm = annotation.algorithm();

      if (clazz == String.class) {
        String valorCampo = (String) FieldAccessUtil.getFieldValue(field, dto);
        if (valorCampo != null && !valorCampo.isBlank()) {
          // Convertir String a char[] para evitar inmutabilidad
          char[] tempChars = valorCampo.toCharArray();

          // Cifrar usando ObjectCipher
          cipher = this.managerFactoryCipher.getCipher(algorithm);
          cipher.apply(field, dto);

          // Limpiar el arreglo de caracteres
          Arrays.fill(tempChars, '\0');
        }
        return;
      }

      if (AbstractMultiCipherTool.isList(clazz)) {
        this.iterateList((List<Object>) FieldAccessUtil.getFieldValue(field, dto), algorithm);
      }
      else {
        this.iterateObject(FieldAccessUtil.getFieldValue(field, dto));
      }
    }
    catch (CryptoException e) {
      log.error(String.valueOf(e));
      throw new CryptoException(e.getMessage());
    }
    finally {
      if (cipher != null) {
        cipher.cleanUp();
      }
    }
  }


  /**
   * iterateObject
   *
   * @param dto
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2024
   * @version: V1.0.0.1
   * @description: iterateObject
   */
  protected void iterateObject(Object dto) {
    if (dto == null) {
      return;
    }
    for (Field field : dto.getClass().getDeclaredFields()) {
      this.validateType(dto, field);
    }
  }

  /**
   * iterateList
   *
   * @param list
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2024
   * @version: V1.0.0.1
   * @description: iterateList
   */
  private void iterateList(List<Object> list,Algorithm algorithm ) {
    if (list == null || list.isEmpty()) {
      return;
    }
    if (list.get(0) != null && list.get(0).getClass() == String.class) {

      ObjectCipher cipher = this.managerFactoryCipher.getCipher(algorithm);
      list.replaceAll((Object value) -> {
        String item = (String) value;
        if (item == null || item.isEmpty()) {
          return item;
        }
        return cipher.apply(item);
      });
    }
    else {
      for (Object object : list) {
        this.iterateObject(object);
      }
    }
  }

  /**
   * isList
   *
   * @param clazz
   * @return
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: isList
   */
  private static boolean isList(Class<?> clazz) {
    return List.class.isAssignableFrom(clazz);
  }


}

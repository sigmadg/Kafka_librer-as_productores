package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.annotations.Encrypted;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * AbstractCipherTool
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: AbstractCipherTool
 */
@Slf4j
public abstract class AbstractCipherTool {
  protected  ObjectCipher cipher;

  /**
   * encrypt
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: encrypt
   * @param dto
   * @param <T>
   */
  public abstract <T> void encrypt(T dto);

  /**
   * decrypt
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: decrypt
   * @param dto
   * @param <T>
   */
  public abstract <T> void decrypt(T dto);

  /**
   * validateType
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: validateType
   * @param dto
   * @param field
   */
  protected void validateType(Object dto, Field field){
    Class<?> clazz = field.getType();
    boolean isEncrypted = field.isAnnotationPresent(Encrypted.class);
    try {
      if (!isEncrypted){
        return;
      }
      if(CharSequence.class.isAssignableFrom(clazz)){
        String valorCampo = (String) FieldAccessUtil.getFieldValue(field, dto);
        if (valorCampo != null && !valorCampo.isEmpty()) {

          char[] tempChars = valorCampo.toCharArray();

          // Aplicar cifrado
          this.cipher.apply(field, dto);

          // Limpiar el arreglo de caracteres
          Arrays.fill(tempChars, '\0');
        }
        return;
      }

      if (isList(clazz)) {
        this.iterateList((List<Object>) FieldAccessUtil.getFieldValue(field, dto));
      }
      else {
        this.iterateObject(FieldAccessUtil.getFieldValue(field, dto));
      }

    }
    catch (CryptoException | UnsupportedOperationException e) {
      log.error("Error al procesar campo cifrado: {}", e.getMessage());
      throw new CryptoException(e.getMessage());
    }
    finally {
      if (this.cipher != null) {
        this.cipher.cleanUp();
      }
    }
  }


  /**
   * iterateObject
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: iterateObject
   * @param dto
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
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: iterateList
   * @param list
   */
  private void iterateList(List<Object> list) {
    if (list == null || list.isEmpty()) {
      return;
    }
    if (list.get(0) != null && list.get(0).getClass() == String.class) {
      list.replaceAll((Object value) -> {
        String item = (String)value;
        if(item == null || item.isEmpty()){
          return item;
        }

        char[] tempChars = item.toCharArray();
        String encrypted = this.cipher.apply(item);
        Arrays.fill(tempChars, '\0');
        return encrypted;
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
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: isList
   * @param clazz
   * @return
   */
  private static boolean isList(Class<?> clazz) {
    return List.class.isAssignableFrom(clazz);
  }




}

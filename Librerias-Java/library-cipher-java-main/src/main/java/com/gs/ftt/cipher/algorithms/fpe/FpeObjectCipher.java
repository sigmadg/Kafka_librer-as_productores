package com.gs.ftt.cipher.algorithms.fpe;

import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.exception.CryptoException;
import com.privacylogistics.FF3Cipher;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.function.Function;

/**
 * AesCipherTool
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: AesCipherTool
 */
@Slf4j
public class FpeObjectCipher implements ObjectCipher {

  // cipher
  private FF3Cipher cipher;
  // accion
  private final Function<String, String> accion;

  /**
   * AesCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: AesCipherTool
   * @param key
   * @param tweak
   * @param alphabet
   * @param mode
   */
  public FpeObjectCipher(String key, String tweak, String alphabet, int mode){
    this.cipher = new FF3Cipher(key, tweak, alphabet);
    switch (mode){
      case Cipher.ENCRYPT_MODE:
        this.accion = this::encryptString;
        break;
      case Cipher.DECRYPT_MODE:
        this.accion = this::decryptString;
        break;
      default:
        throw new CryptoException("modo de cifrado inválido");
    }
  }

  /**
   * AesCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: AesCipherTool
   * @param field
   * @param object
   */

  @Override
  public void apply(Field field, Object object) {
    try {
      String originalValue = (String) FieldAccessUtil.getFieldValue(field, object);
      if (originalValue == null || originalValue.isEmpty()) {
        return;
      }
      char[] tempChars = originalValue.toCharArray();
      String processedValue = this.accion.apply(originalValue);
      log.debug("Campo {} procesado: {}", field.getName(), processedValue);
      FieldAccessUtil.setField(field, object, processedValue);
      Arrays.fill(tempChars, '\0');
    }
    catch (Exception e) {
      log.error("Error al aplicar cifrado FPE en campo {}: {}", field.getName(), e.getMessage(), e);
      throw new CryptoException("Error al aplicar cifrado FPE: " + e.getMessage());
    }
  }


  /**
   * AesCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: AesCipherTool
   * @param value
   * @return
   */

  @Override
  public String apply(String value) {
    if (value == null || value.isEmpty()) {
      return value;
    }
    char[] tempChars = value.toCharArray();
    String result = this.accion.apply(value);
    Arrays.fill(tempChars, '\0');
    return result;
  }


  /**
   * AesCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: AesCipherTool
   * @param input
   * @return
   */
  public String encryptString(String input) {
    try {
      return this.cipher.encrypt(input);
    }
    catch (BadPaddingException | IllegalBlockSizeException e) {
      log.error(String.valueOf(e));
      throw new CryptoException(e.getMessage());
    }
  }

  /**
   * AesCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: AesCipherTool
   * @param input
   * @return
   */
  public String decryptString(String input) {
    try {
      return this.cipher.decrypt(input);
    }
    catch (BadPaddingException | IllegalBlockSizeException e) {
      log.error(String.valueOf(e));
      throw new CryptoException(e.getMessage());
    }
  }

  /**
   * cleanUp
   * Limpieza de la referencia a cipher
   */
  @Override
  public void cleanUp() {
    if (this.cipher != null) {
      try {
        this.cipher = null;
        log.debug("FF3Cipher limpiado correctamente");
      }
      catch (Exception e) {
        log.warn("Error al limpiar FF3Cipher: {}", e.getMessage(), e);
      }
    }
  }

}

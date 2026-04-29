package com.gs.ftt.cipher.algorithms.fernet;

import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.constant.CryptoConstants;
import com.gs.ftt.cipher.exception.CryptoException;
import com.macasaet.fernet.Key;
import com.macasaet.fernet.StringValidator;
import com.macasaet.fernet.Token;
import com.macasaet.fernet.Validator;
import lombok.extern.slf4j.Slf4j;


import javax.crypto.Cipher;
import java.lang.reflect.Field;
import java.time.Duration;
import java.time.temporal.TemporalAmount;

/**
 * fernet object cipher
 *
 * @author Angel Santander / Yorbin Nuñez / Christian Neri
 * @ultimaModificacion - octubre 2024
 * @version: V1.0.0.1
 * @description: AesCipherTool
 */
@Slf4j
public class FernetObjectCipher implements ObjectCipher {

  private Key key;
  private Validator<String> validator;


  private int mode;


  /**
   * fernet object cipher
   *
   * @param keyString
   * @param mode
   * @author Angel Santander / Yorbin Nuñez / Christian Neri
   * @ultimaModificacion - octubre 2024
   * @version: V1.0.0.1
   * @description: AesCipherTool
   */
  public FernetObjectCipher(String keyString, int mode, Long timeToLive) {
    super();
    this.mode = mode;

    switch (mode) {
      case Cipher.ENCRYPT_MODE:
        break;
      case Cipher.DECRYPT_MODE:
        setTimeToLive(timeToLive);
        break;
      default:
        throw new CryptoException("Modo inválido");
    }
    generateKey(keyString);
  }

  private void setTimeToLive(Long timeToLive) {
    this.validator = new StringValidator() {
      @Override
      public TemporalAmount getTimeToLive() {
        if (timeToLive == null || timeToLive == 0L) {
          return Duration.ofSeconds(CryptoConstants.THREE_MINUTES);
        }
        return Duration.ofSeconds(timeToLive);
      }
    };
  }

  /**
   * generate key
   *
   * @param keyString keyString
   * @author Angel Santander / Yorbin Nuñez / Christian Neri
   * @ultimaModificacion - octubre 2024
   * @version: V1.0.0.1
   * @description: generateKey
   */
  private void generateKey(String keyString) {
    this.key = new Key(keyString);
  }

  public String crypto(String value) {
    switch (mode) {
      case Cipher.ENCRYPT_MODE:
        return encrypt(value);
      case Cipher.DECRYPT_MODE:
        return decrypt(value);
      default:
        throw new CryptoException("Modo inválido");
    }
  }

  /**
   * encrypt
   *
   * @param value value
   * @return {@link String}
   * @author Angel Santander / Yorbin Nuñez / Christian Neri
   * @ultimaModificacion - octubre 2024
   * @version: V1.0.0.1
   * @description: encrypt
   * @see String
   */
  public String encrypt(String value) {
    Token token = Token.generate(key, value);
    return token.serialise();
  }

  /**
   * decrypt
   *
   * @param value value
   * @return {@link String}
   * @author Angel Santander / Yorbin Nuñez / Christian Neri
   * @ultimaModificacion - octubre 2024
   * @version: V1.0.0.1
   * @see String
   */
  public String decrypt(String value) {
    Token token = Token.fromString(value);
    return token.validateAndDecrypt(key, validator);
  }

  /**
   * apply
   *
   * @param field  field
   * @param object object
   * @author Angel Santander / Yorbin Nuñez / Christian Neri
   * @ultimaModificacion - octubre 2024
   * @version: V1.0.0.1
   */
  @Override
  public void apply(Field field, Object object) {
    String encryptedValue = this.apply((String) FieldAccessUtil.getFieldValue(field, object));
    log.debug("campo " + field.getName() + ": valor: " + encryptedValue);
    FieldAccessUtil.setField(field, object, crypto(encryptedValue));
  }

  /**
   * apply
   *
   * @param value value
   * @return {@link String}
   * @author Angel Santander / Yorbin Nuñez / Christian Neri
   * @ultimaModificacion - octubre 2024
   * @see String
   */
  @Override
  public String apply(String value) {
    return crypto(value);
  }

}

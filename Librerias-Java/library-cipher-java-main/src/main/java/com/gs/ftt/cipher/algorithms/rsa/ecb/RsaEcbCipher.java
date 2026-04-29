package com.gs.ftt.cipher.algorithms.rsa.ecb;

import com.gs.ftt.cipher.algorithms.rsa.KeyUtil;
import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import java.lang.reflect.Field;

import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;

import java.util.Arrays;
import java.util.function.Function;
import static com.gs.ftt.cipher.common.PropertiesUtil.getProperty;

/**
 *
 *
 *
 *
 * RsaCipher
 *
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: RsaCipher
 */
@Slf4j
public class RsaEcbCipher implements ObjectCipher {

  //Hilos de ejecución
  private ThreadLocal<Cipher> cipherStore = new ThreadLocal<>();
  private Key key;
  private Function<byte[], String> bytesToString;
  private int option;


  /**
   * RsaEcbCipher
   *
   * @param keyString
   * @param option
   * @author Angel Santander / Yorbin Nuñez
   * @version: V1.0.0.1
   * @description: RsaCipher
   */

  public RsaEcbCipher(String keyString, int option) {
    this.option = option;
    switch (option) {
      case Cipher.ENCRYPT_MODE:

        this.bytesToString = Base64::encodeBase64String;
        this.key = KeyUtil.createPublicKey(keyString);
        break;
      case Cipher.DECRYPT_MODE:

        this.bytesToString = String::new;
        this.key = KeyUtil.createPrivateKey(keyString);
        break;
      default:
        throw new CryptoException("modo de cifrado inválido para RSA");
    }
  }

  /**
   * cleanUp
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description:  cleanUp
   */
  @Override
  public void cleanUp() {
    if (this.cipherStore != null) {
      this.cipherStore.remove();
    }
  }

  void initCipher(){
    try{

      this.cipherStore.set(Cipher.getInstance(getProperty("RSA")));
      this.cipherStore.get().init(option, key);
    }
    catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
      log.error(String.valueOf(e));
      cleanUp();
      throw new CryptoException(String.valueOf(e));
    }
    catch (InvalidKeyException e) {
      log.error(String.valueOf(e));
      cleanUp();
      throw new CryptoException(String.valueOf(e));
    }
  }

  /**
   * apply
   *
   * @param value
   * @return
   * @author Angel Santander / Yorbin Nuñez
   * @version: V1.0.0.1
   * @description: apply
   */
  @Override
  public String apply(String value) {
    return this.encryptString(value.toCharArray());
  }

  /**
   * apply
   *
   * @param field
   * @param dto
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: apply
   */
  @Override
  public void apply(Field field, Object dto) {
    //Aplicar la encriptación al campo
    String encryptedValue = this.encryptString(((String) FieldAccessUtil.getFieldValue(field, dto)).toCharArray());
    FieldAccessUtil.setField(field, dto, encryptedValue);
  }


  /**
   * encryptString
   *
   * @param content
   * @return
   * @throws CryptoException
   * @author Angel Santander / Yorbin Nuñez
   * @version: V1.0.0.1
   * @description: encryptString
   */
  public String encryptString(char[] contentChars) throws CryptoException {
    byte[] contentBytes = new byte[contentChars.length];
    for (int i = 0; i < contentChars.length; i++) {
      contentBytes[i] = (byte) contentChars[i];
    }

    try {
      if (this.cipherStore.get() == null) {
        log.debug(Thread.currentThread().getId() + " Se está creando una nueva instancia");
        initCipher();
      }

      return this.bytesToString.apply(
              this.cipherStore.get().doFinal(contentBytes)
      );
    }
    catch (IllegalBlockSizeException | BadPaddingException e) {
      log.error(String.valueOf(e));
      throw new CryptoException(e.getMessage());
    }
    finally {
      Arrays.fill(contentChars, '\0');
      Arrays.fill(contentBytes, (byte) 0);
      cleanUp();
    }
  }
}


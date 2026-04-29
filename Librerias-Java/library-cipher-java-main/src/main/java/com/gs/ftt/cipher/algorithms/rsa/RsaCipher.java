package com.gs.ftt.cipher.algorithms.rsa;

import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.lang.reflect.Field;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.spec.MGF1ParameterSpec;
import java.util.Arrays;
import java.util.function.Function;

/**
 * RsaCipher
 *
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: RsaCipher
 */
@Slf4j
public class RsaCipher implements ObjectCipher {

  // inputMapper
  private Function<String, byte[]> inputMapper;
  // outputMapper
  private Function<byte[], String> outputMapper;

  private ThreadLocal<Cipher> cipherStore = new ThreadLocal<>();

  private OAEPParameterSpec oaepParameterSpec =
          new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256,
                  PSource.PSpecified.DEFAULT);

  private Key key;
  private int mode;

  /**
   * RsaCipher
   *
   * @param keyString
   * @param mode
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: RsaCipher
   */
  public RsaCipher(String keyString, int mode) {
    this.mode = mode;

    switch (mode) {
      case Cipher.ENCRYPT_MODE:
        this.inputMapper = String::getBytes;
        this.outputMapper = Base64::encodeBase64String;
        this.key = KeyUtil.createPublicKey(keyString);
        break;
      case Cipher.DECRYPT_MODE:
        this.inputMapper = Base64::decodeBase64;
        this.outputMapper = String::new;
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
      this.cipherStore.set(Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"));
    }
    catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
      log.error(String.valueOf(e));
      cleanUp();
      throw new CryptoException(String.valueOf(e));
    }
    try {
      this.cipherStore.get().init(mode, key, this.oaepParameterSpec);
    }
    catch (InvalidKeyException | InvalidAlgorithmParameterException e) {
      log.error(String.valueOf(e));
      cleanUp();
      throw new CryptoException(String.valueOf(e));
    }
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
    String encryptedValue = this.encryptString(((String) FieldAccessUtil.getFieldValue(field, dto)).toCharArray());
    log.debug("campo " + field.getName() + ": valor: " + encryptedValue);
    FieldAccessUtil.setField(field, dto, encryptedValue);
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
   * encryptString
   *
   * @param value
   * @return
   * @throws CryptoException
   * @author Angel Santander / Yorbin Nuñez
   * @version: V1.0.0.1
   * @description: encryptString
   */
  public String encryptString(char[] value) throws CryptoException {
    String stringValue = new String(value);

    try {
      if (this.cipherStore.get() == null) {
        log.debug(Thread.currentThread().threadId() + " Se está creando una nueva instancia");
        initCipher();
      }

          // Usar los inputMappers correctos como en la versión original
      byte[] inputBytes = this.inputMapper.apply(stringValue);
      byte[] resultBytes = this.cipherStore.get().doFinal(inputBytes);
      return this.outputMapper.apply(resultBytes);

    }
    catch (IllegalBlockSizeException | BadPaddingException e) {
      log.error(String.valueOf(e));
      throw new CryptoException(e.getMessage());
    }
    finally {
        // Limpiar el char[] por seguridad (para Checkmarx)
      Arrays.fill(value, '\0');
        // NO llamar cleanUp() aquí - eso rompe la reutilización del cipher
    }
  }

}


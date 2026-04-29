package com.gs.ftt.cipher.algorithms.ecies;


import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import java.util.Arrays;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.lang.reflect.Field;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.function.Function;

import static com.gs.ftt.cipher.common.PropertiesUtil.getProperty;

@Slf4j
public class EciesCipher implements ObjectCipher {

  private  ThreadLocal<Cipher> cipherEcies = new ThreadLocal<>();
  private Key key;
  private int mode;
  // inputMapper
  private Function<String, byte[]> inputMapper;
  // outputMapper
  private Function<byte[], String> outputMapper;


  public EciesCipher(String keyString, int mode) {
    this.mode = mode;

    switch (mode) {
      case Cipher.ENCRYPT_MODE:
        this.key = KeyUtil.createPublicKey(keyString);
        this.inputMapper = String::getBytes;
        this.outputMapper = Base64::encodeBase64String;
        break;
      case Cipher.DECRYPT_MODE:
        this.key = KeyUtil.createPrivateKey(keyString);
        this.inputMapper = Base64::decodeBase64;
        this.outputMapper = String::new;
        break;
      default:
        throw new CryptoException("modo de cifrado inválido");
    }

  }


  @Override
  public void cleanUp() {
    if (this.cipherEcies != null) {
      this.cipherEcies.remove();
      }
  }


  /**
   * apply
   *
   * @param field
   * @param dto
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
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
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: apply
   */
  @Override
  public String apply(String value) {
    return this.encryptString(value.toCharArray());
  }

  void initCipher() {
    try {
      this.cipherEcies.set(Cipher.getInstance(getProperty("ECIES"), new BouncyCastleProvider()));
      this.cipherEcies.get().init(this.mode, this.key);
    }
    catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
      log.error("error {}",String.valueOf(e));
      cleanUp();
      throw new CryptoException(String.valueOf(e));
    }
    catch (InvalidKeyException e) {
      log.error("error {}",String.valueOf(e));
      cleanUp();
      throw new CryptoException(String.valueOf(e));
    }

  }

  public String encryptString(char[] valueChars) throws CryptoException {
    String stringValue = new String(valueChars);

    try {
      if (this.cipherEcies.get() == null) {
        log.debug(Thread.currentThread().getName() + " Se está creando una nueva instancia para ECIES");
        initCipher();
      }

            // Usar los inputMappers correctos como en la versión original
      byte[] inputBytes = this.inputMapper.apply(stringValue);
      byte[] resultBytes = this.cipherEcies.get().doFinal(inputBytes);
      return this.outputMapper.apply(resultBytes);

    }
    catch (IllegalBlockSizeException | BadPaddingException e) {
      log.error(String.valueOf(e));
      throw new CryptoException(e.getMessage());
    }
    finally {
          // Limpiar solo el char[] por seguridad (para Checkmarx)
      Arrays.fill(valueChars, '\0');
          // NO llamar cleanUp() aquí - eso rompe la reutilización del cipher
    }
  }

}

package com.gs.ftt.cipher.algorithms.aes.gcm;

import com.gs.ftt.cipher.algorithms.aes.AesObjectCipher;
import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;


import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.function.Function;

import static com.gs.ftt.cipher.common.PropertiesUtil.getProperty;

@Slf4j
public class AesGcmObjectCipher implements ObjectCipher {

  // INITIALIZATION_VECTOR_SIZE
  public static final Integer INITIALIZATION_VECTOR_SIZE = 12;
  public static final String AES_KEYSPEC = "AES";
  public static final Integer GCM_NUMBER = 128;
  private Function<byte[], byte[]> operation;
  // inputMapper
  private Function<String, byte[]> inputMapper;
  // ouputMapper
  private Function<byte[], String> ouputMapper;
  // aesKey
  private SecretKeySpec aesKey;
  private byte[] hash;




  public AesGcmObjectCipher(String aesKey, String hash, int mode){
    super();
    this.aesKey =
        new SecretKeySpec(Base64.decodeBase64(aesKey.getBytes(StandardCharsets.UTF_8)), AES_KEYSPEC);
    this.hash = hash.getBytes(StandardCharsets.UTF_8);
    switch (mode){
      case Cipher.ENCRYPT_MODE:
        this.initEncrypt();
        break;
      case Cipher.DECRYPT_MODE:
        this.initDecrypt(this.aesKey);
        break;
      default:
        throw new CryptoException("Modo inválido");
    }
  }

  /**
   * initEncrypt
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.3
   * @description:  initEncrypt
   */
  private void initEncrypt(){
    this.operation = this::encrypt;
    this.inputMapper = String::getBytes;
    this.ouputMapper = Base64::encodeBase64String;
  }

  /**
   * encrypt
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.3
   * @description: encrypt
   * @param plain
   * @return
   */
  public byte[] encrypt(byte[] plain){
    // cipher
    Cipher cipher;
    byte[] cipherText;
    byte [] iv = new byte[INITIALIZATION_VECTOR_SIZE];
    SecureRandom secureRandom = new SecureRandom();
    secureRandom.nextBytes(iv);

    try {
      cipher = Cipher.getInstance(getProperty("AESGCM"));
      cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(GCM_NUMBER, iv));
      cipher.updateAAD(this.hash);
      cipherText = cipher.doFinal(plain);
      return concatenateBytes(iv, cipherText);
    }
    catch (IllegalBlockSizeException | BadPaddingException | NoSuchAlgorithmException | NoSuchPaddingException |
           InvalidKeyException | InvalidAlgorithmParameterException e) {
      log.error(String.valueOf(e));
      throw new CryptoException("Error al cifrar con AES");
    }
  }

  /**
   * initDecrypt
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.1
   * @description: initDecrypt
   * @param aesKey
   */
  private void initDecrypt(SecretKeySpec aesKey){
    this.operation = this::decrypt;
    this.inputMapper = Base64::decodeBase64;
    this.ouputMapper = String::new;
    this.aesKey = aesKey;
  }

  /**
   * decrypt
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.1
   * @description: decrypt
   * @param encrypted
   * @return
   */
  public byte[] decrypt(byte[] encrypted) {
    if(encrypted.length < INITIALIZATION_VECTOR_SIZE){
      String detail = "No tiene bytes para descifrar";
      log.error(detail);
      throw new CryptoException(detail);
    }

    int cipherTextLength = encrypted.length - INITIALIZATION_VECTOR_SIZE;
    Cipher decipher;
    try {
      decipher = Cipher.getInstance(getProperty("AESGCM"));
      decipher.init(Cipher.DECRYPT_MODE, this.aesKey,
          new GCMParameterSpec(GCM_NUMBER, encrypted, 0,INITIALIZATION_VECTOR_SIZE));
      decipher.updateAAD(this.hash);
      return decipher.doFinal(encrypted, INITIALIZATION_VECTOR_SIZE, cipherTextLength);
    }
    catch (NoSuchAlgorithmException| NoSuchPaddingException|
           InvalidKeyException| InvalidAlgorithmParameterException|IllegalBlockSizeException| BadPaddingException e) {
      log.error(String.valueOf(e));
      throw new CryptoException("Error al decifrar con AES/GCM");
    }

  }

  /**
   * concatenateBytes
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.3
   * @description: concatenateBytes
   * @param first
   * @param second
   * @return
   */
  public static byte[] concatenateBytes(byte[] first, byte[] second) {
    byte[] concatBytes = new byte[first.length + second.length];
    System.arraycopy(first, AesObjectCipher.INDEX_0, concatBytes, AesObjectCipher.INDEX_0, first.length);
    System.arraycopy(second, AesObjectCipher.INDEX_0, concatBytes, first.length, second.length);
    return concatBytes;

  }

  /**
   * apply
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.3
   * @description: apply
   * @param value
   * @return
   */
  @Override
  public String apply(String value) {
    return this.ouputMapper.apply(this.operation.apply(this.inputMapper.apply(value)));
  }

  /**
   * apply
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.1
   * @description:  apply
   * @param field
   * @param object
   */
  @Override
  public void apply(Field field, Object object) {
    String encryptedValue = this.apply((String) FieldAccessUtil.getFieldValue(field, object));
    log.debug("campo "+ field.getName() + ": valor: "+encryptedValue);
    FieldAccessUtil.setField(field,object,encryptedValue);
  }
}

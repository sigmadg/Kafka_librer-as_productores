package com.gs.ftt.cipher.algorithms.ecies;

import com.gs.ftt.cipher.constant.CryptoConstants;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * KeyUtil
 *
 * @author Angel Santander / Yorbin Nuñez
 * @version: V1.0.0.1
 * @description: KeyUtil
 */
@Slf4j
public final class KeyUtil {

  /**
   * AesCipherTool
   *
   * @author Angel Santander / Yorbin Nuñez
   * @version: V1.0.0.1
   * @description: KeyUtil
   */
  private KeyUtil() {
    // Private constructor
  }

  /**
   * @param encodePrivateKey
   * @return
   * @author Angel Santander / Yorbin Nuñez
   * @version: V1.0.0.1
   */
  public static PrivateKey createPrivateKey(String encodePrivateKey) {
    byte[] decodedPrivateKey = Base64.decodeBase64(encodePrivateKey);
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decodedPrivateKey);
    PrivateKey privateKey = null;
    try {
      KeyFactory keyFactor = KeyFactory.getInstance(CryptoConstants.ECIES);
      privateKey = keyFactor.generatePrivate(spec);
    }
    catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
      log.error(String.valueOf(e));
      log.error("Error al generar llave  privada" + encodePrivateKey);
      throw new CryptoException(e.getMessage());
    }

    return privateKey;
  }

  /**
   * @param encodePublicKey
   * @return
   * @author Angel Santander / Yorbin Nuñez
   * @version: V1.0.0.1
   */
  public static PublicKey createPublicKey(String encodePublicKey) {
    byte[] decodedPublicKey = Base64.decodeBase64(encodePublicKey);
    PublicKey publicKey = null;
    try {
      X509EncodedKeySpec spec = new X509EncodedKeySpec(decodedPublicKey);
      KeyFactory keyFactor;
      keyFactor = KeyFactory.getInstance(CryptoConstants.ECIES);
      publicKey = keyFactor.generatePublic(spec);
    }
    catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
      log.error(String.valueOf(e));
      throw new CryptoException(e.getMessage());
    }
    return publicKey;
  }


}

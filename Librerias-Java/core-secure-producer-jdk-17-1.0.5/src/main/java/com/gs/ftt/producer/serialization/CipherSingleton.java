package com.gs.ftt.producer.serialization;

import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The type Cipher singleton.
 */
@Slf4j
public final class CipherSingleton {

  private static final Map<String, AbstractCipherTool> instances = new ConcurrentHashMap<>();
  private static String currentCipherId;

  private CipherSingleton() {
    // singleton
  }

  /**
   * Sets instance.
   *
   * @param algorithm the algorithm
   * @param instance  the instance
   */
  public static void setInstance(String algorithm, AbstractCipherTool instance) {
    CipherSingleton.instances.put(algorithm, instance);
  }

  /**
   * Sets cipher key.
   *
   * @param currentCipherId the cipher key
   */
  public static void setCurrentCipherId(String currentCipherId) {
    CipherSingleton.currentCipherId = currentCipherId;
  }

  /**
   * Gets cipherEntranceTool.
   *
   * @return the getEntranceTool
   */
  public static String getCurrentCipherId() {
    return CipherSingleton.currentCipherId;
  }

  /**
   * Gets instance.
   *
   * @param algorithm the algorithm
   * @return the instance
   */
  public static AbstractCipherTool getInstance(String algorithm) {
    
    AbstractCipherTool cipherTool = CipherSingleton.instances.get(algorithm);
    if (cipherTool == null) {
      log.info("The keys consumer didn't created a cipher instance");
      throw new SecureProducerConfigException("Cannot retrieve keys");
    }
    return cipherTool;
  }

}

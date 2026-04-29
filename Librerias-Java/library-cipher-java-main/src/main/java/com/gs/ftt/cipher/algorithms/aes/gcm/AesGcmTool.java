package com.gs.ftt.cipher.algorithms.aes.gcm;

import com.gs.ftt.cipher.common.AbstractCipherTool;

public class AesGcmTool extends AbstractCipherTool {
  /**
   * AesCipherTool
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.3
   * @description: AesCipherTool
   */
  public AesGcmTool(String aesKey, String hash, int mode){
    this.cipher = new AesGcmObjectCipher(aesKey, hash, mode);
  }
  /**
   * encrypt
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.1
   * @description: encrypt
   */
  @Override
  public <T> void encrypt(T dto) {
    this.iterateObject(dto);
  }
  /**
   * decrypt
   * @author CoE Backend
   * @ultimaModificacion - noviembre 2024
   * @version: V1.0.0.3
   * @description: decrypt
   */
  @Override
  public <T> void decrypt(T dto) {
    this.iterateObject(dto);
  }
}

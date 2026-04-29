package com.gs.ftt.cipher.algorithms.fpe;

import com.gs.ftt.cipher.common.AbstractCipherTool;

/**
 * FpeCipherTool
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: FpeCipherTool
 */
public class FpeCipherTool extends AbstractCipherTool {
  /**
   * FpeCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: FpeCipherTool
   * @param key
   * @param tweak
   * @param alphabet
   * @param mode
   */
  public FpeCipherTool(String key, String tweak, String alphabet, int mode){
    this.cipher = new FpeObjectCipher(key, tweak, alphabet, mode);
  }

  /**
   * encrypt
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: encrypt
   * @param dto
   * @param <T>
   */
  @Override
  public <T> void encrypt(T dto) {
    this.iterateObject(dto);
  }

  /**
   * decrypt
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: decrypt
   * @param dto
   * @param <T>
   */
  @Override
  public <T> void decrypt(T dto) {
    this.encrypt(dto);
  }
}

package com.gs.ftt.cipher.algorithms.rsa.ecb;

import com.gs.ftt.cipher.common.AbstractCipherTool;
import lombok.extern.slf4j.Slf4j;

/**
 * RsaCipherTool
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: RsaCipherTool
 */
@Slf4j
public class RsaEcbCipherTool extends AbstractCipherTool {
  /**
   * RsaCipherTool
   * @author  Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: RsaCipherTool
   * @param stringKey
   * @param mode
   */
  public RsaEcbCipherTool(String stringKey, int mode){
    this.cipher = new RsaEcbCipher(stringKey, mode);
  }

  /**
   * encrypt
   * @author Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: encrypt
   * @param dto
   * @param <T>
   */
  public <T> void encrypt(T dto) {
    this.iterateObject(dto);
  }

  /**
   * decrypt
   * @author  Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: decrypt
   * @param dto
   * @param <T>
   */
  public <T> void decrypt(T dto) {
    this.encrypt(dto);
  }
}

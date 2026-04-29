package com.gs.ftt.cipher.algorithms.rsa;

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
public class RsaCipherTool extends AbstractCipherTool {
  /**
   * RsaCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: RsaCipherTool
   * @param stringKey
   * @param mode
   */
  public RsaCipherTool(String stringKey, int mode){
    this.cipher = new RsaCipher(stringKey, mode);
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
  public <T> void decrypt(T dto) {
    this.encrypt(dto);
  }
}

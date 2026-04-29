package com.gs.ftt.cipher.algorithms.ecies;

import com.gs.ftt.cipher.common.AbstractCipherTool;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EciesCipherTool extends AbstractCipherTool {



  public EciesCipherTool(String stringKey, int mode){
    this.cipher = new EciesCipher(stringKey, mode);
  }


  /**
   * encrypt
   *
   * @param dto
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: encrypt
   */
  @Override
  public <T> void encrypt(T dto) {
    this.iterateObject(dto);
  }

  /**
   * decrypt
   *
   * @param dto
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - mayo 2023
   * @version: V1.0.0.1
   * @description: decrypt
   */
  @Override
  public <T> void decrypt(T dto) {
    this.iterateObject(dto);
  }
}

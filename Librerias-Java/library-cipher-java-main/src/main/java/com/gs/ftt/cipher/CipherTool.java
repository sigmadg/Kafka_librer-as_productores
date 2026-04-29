package com.gs.ftt.cipher;

import com.gs.ftt.cipher.common.AbstractMultiCipherTool;
import com.gs.ftt.cipher.common.ManagerFactoryCipher;
import com.gs.ftt.cipher.model.Access;

/**
 * AesCipherTool
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: AesCipherTool
 */
public class CipherTool extends AbstractMultiCipherTool {
  /**
   * AesCipherTool
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: AesCipherTool
   */
  public CipherTool(Access accesos, int mode){
    this.managerFactoryCipher = new ManagerFactoryCipher(accesos,mode);
  }
  /**
   * encrypt
   * @author Angel Santander / Yorbin Nuñez
   * @ultimaModificacion - enero 2023
   * @version: V1.0.0.1
   * @description: encrypt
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
   */
  @Override
  public <T> void decrypt(T dto) {
    this.iterateObject(dto);
  }



}

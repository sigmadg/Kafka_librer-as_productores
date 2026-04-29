package com.gs.ftt.cipher.algorithms.fernet;

import com.gs.ftt.cipher.common.AbstractCipherTool;

public class FernetCipherTool extends AbstractCipherTool {

  public FernetCipherTool(String stringKey, int mode, Long timeToLive) {
    this.cipher = new FernetObjectCipher(stringKey, mode, timeToLive);
  }

  @Override
  public <T> void encrypt(T dto) {
    this.iterateObject(dto);
  }

  @Override
  public <T> void decrypt(T dto) {
    this.iterateObject(dto);
  }
}

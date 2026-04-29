package com.gs.ftt.cipher.factory;

import com.gs.ftt.cipher.algorithms.aes.AesObjectCipher;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.model.Access;


public class AesCipherFactory implements ObjectCipherFactory{

  @Override
  public ObjectCipher createCipher(int modo, Access access) {
    return   new AesObjectCipher(access.getSymmetricCode(),access.getAuthenticationHashCode(),modo);
  }
}

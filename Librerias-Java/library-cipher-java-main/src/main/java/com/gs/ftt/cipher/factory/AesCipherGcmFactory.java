package com.gs.ftt.cipher.factory;

import com.gs.ftt.cipher.algorithms.aes.gcm.AesGcmObjectCipher;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.model.Access;

public class AesCipherGcmFactory implements ObjectCipherFactory{
  @Override
  public ObjectCipher createCipher(int modo, Access access) {
    return new AesGcmObjectCipher(access.getSymmetricCode(),access.getAuthenticationHashCode(),modo);
  }
}

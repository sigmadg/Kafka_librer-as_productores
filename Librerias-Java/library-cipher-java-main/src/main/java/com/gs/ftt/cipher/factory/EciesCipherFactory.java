package com.gs.ftt.cipher.factory;

import com.gs.ftt.cipher.algorithms.ecies.EciesCipher;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.model.Access;

import javax.crypto.Cipher;


public class EciesCipherFactory implements ObjectCipherFactory {
  @Override
  public ObjectCipher createCipher(int modo, Access access) {
    String key = access.getPrivateAccess();
    if (modo == Cipher.ENCRYPT_MODE) {
      key = access.getPublicAccess();
    }
    return new EciesCipher(key, modo);

  }
}

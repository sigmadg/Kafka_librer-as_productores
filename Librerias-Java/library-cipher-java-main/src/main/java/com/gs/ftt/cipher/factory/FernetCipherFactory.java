package com.gs.ftt.cipher.factory;

import com.gs.ftt.cipher.algorithms.fernet.FernetObjectCipher;
import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.model.Access;

public class FernetCipherFactory implements ObjectCipherFactory{
  @Override
  public ObjectCipher createCipher(int modo, Access access) {
    return   new FernetObjectCipher(access.getSymmetricCodeFernet(),modo, access.getTimeToLive());
  }
}

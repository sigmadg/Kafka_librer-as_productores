package com.gs.ftt.cipher.factory;

import com.gs.ftt.cipher.common.ObjectCipher;
import com.gs.ftt.cipher.model.Access;


public interface ObjectCipherFactory {
  ObjectCipher createCipher(int modo, Access access);
}

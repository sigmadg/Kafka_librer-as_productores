package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.algorithms.enums.Algorithm;
import com.gs.ftt.cipher.annotations.Encrypted;

@lombok.ToString
@lombok.Data
public class ObjectETest {
  @Encrypted(algorithm = Algorithm.ECIES_BC)
  private String atributoEcies;
  @Encrypted(algorithm = Algorithm.AES_CBC_PKCS5PADDING)
  private String atributoAes;

}

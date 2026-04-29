package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.algorithms.enums.Algorithm;
import com.gs.ftt.cipher.annotations.Encrypted;

@lombok.ToString
@lombok.Data
public class ObjectFTest {
  @Encrypted(algorithm = Algorithm.AES_CBC_PKCS5PADDING)
  private String atributoAes;
  @Encrypted(algorithm = Algorithm.RSA_ECB_OAEPWITHSHA_256ANDMGF1PADDING)
  private String atributoRsa;

}

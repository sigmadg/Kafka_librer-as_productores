package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.algorithms.enums.Algorithm;
import com.gs.ftt.cipher.annotations.Encrypted;

import java.io.Serializable;

@lombok.ToString
@lombok.Data
@lombok.AllArgsConstructor
public class ObjectFernetTest implements Serializable {
  private static final long serialVersionUID = -3611239134283391747L;

  @Encrypted(algorithm = Algorithm.FERNET)
  private String cadena;
}

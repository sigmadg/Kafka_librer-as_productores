package com.gs.ftt.core.secure.consumer.autoconfigure.mocks;

import com.gs.ftt.cipher.annotations.Encrypted;

import java.io.Serializable;

@lombok.ToString
@lombok.Data
@lombok.AllArgsConstructor
public class ObjetoBTest implements Serializable {
  static final long serialVersionUID = 1l;
  @Encrypted
  private CharSequence atributo;
}

package com.gs.ftt.core.secure.consumer.autoconfigure.mocks;


import com.gs.ftt.cipher.annotations.Encrypted;

import java.io.Serializable;
import java.util.List;

@lombok.ToString
@lombok.Data
public class ObjetoATest implements Serializable {
  static final long serialVersionUID = 1l;
  @Encrypted
  private CharSequence cadena;
  @Encrypted
  private CharSequence emptyString;
  @Encrypted
  private CharSequence nullString;
  private CharSequence claro;
  @Encrypted
  private List<CharSequence> cadenas;
  @Encrypted
  private List<CharSequence> emptyList;
  @Encrypted
  private ObjetoBTest anidado;
  @Encrypted
  private List<ObjetoBTest> listaObjetosAnidados;
  @Encrypted
  private List<CharSequence> nullList;
  @Encrypted
  private ObjetoBTest nullObject;
  @Encrypted
  private List<ObjetoBTest> listOfNulls;

  @Encrypted
  private List<ObjetoBTest> listObjectMixedNulls;

  @Encrypted
  private List<CharSequence> listStringMixedNulls;

}

package com.gs.ftt.cipher.common;


import com.gs.ftt.cipher.annotations.Encrypted;

import java.io.Serializable;
import java.util.List;

@lombok.ToString
@lombok.Data
public class ObjetoATest implements Serializable {
  static final long serialVersionUID = 1l;
  @Encrypted
  private String cadena;
  @Encrypted
  private String emptyString;
  @Encrypted
  private String nullString;
  private String claro;
  @Encrypted
  private List<String> cadenas;
  @Encrypted
  private List<String> emptyList;
  @Encrypted
  private ObjetoBTest anidado;
  @Encrypted
  private List<ObjetoBTest> listaObjetosAnidados;
  @Encrypted
  private List<String> nullList;
  @Encrypted
  private ObjetoBTest nullObject;
  @Encrypted
  private List<ObjetoBTest> listOfNulls;

  @Encrypted
  private List<ObjetoBTest> listObjectMixedNulls;

  @Encrypted
  private List<String> listStringMixedNulls;

}

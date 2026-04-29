package com.gs.ftt.cipher.common;

import java.util.ArrayList;
import java.util.List;

public class FakeObjectFactoryTest {
  public static ObjetoATest getUnsupportedObject(){
    ObjetoATest object = FakeObjectFactoryTest.getObject();
    object.setNullList(List.of("no", "funciona"));
    return object;
  }
  public static ObjetoATest getObject(){
    ObjetoATest prueba = new ObjetoATest();

    prueba.setCadena("cadena cifrada");
    prueba.setClaro("cadena en claro");
    prueba.setNullString(null);
    prueba.setEmptyString("");

    prueba.setEmptyList(new ArrayList<>());

    List<String> listaCadenas = new ArrayList<>();
    listaCadenas.add("cadena 1");
    listaCadenas.add("cadena 2");
    listaCadenas.add("cadena 3");
    prueba.setCadenas(listaCadenas);

    List<String> listaCadenasNull = new ArrayList<>();
    listaCadenasNull.add("cadena mixed 1");
    listaCadenasNull.add("");
    listaCadenasNull.add(null);
    prueba.setListStringMixedNulls(listaCadenasNull);

    List<ObjetoBTest> listaObjectsNull = new ArrayList<>();
    listaObjectsNull.add(new ObjetoBTest("object mixed 1"));
    listaObjectsNull.add(null);
    listaObjectsNull.add(null);
    prueba.setListObjectMixedNulls(listaObjectsNull);

    List<ObjetoBTest> listNulls = new ArrayList<>();
    listNulls.add(null);
    listNulls.add(null);
    listNulls.add(null);
    prueba.setListOfNulls(listNulls);

    ObjetoBTest objetoB = new ObjetoBTest("anidado 1");

    prueba.setAnidado(objetoB);

    List<ObjetoBTest> listaObjetos = new ArrayList<>();
    listaObjetos.add(new ObjetoBTest("objeto 1"));
    listaObjetos.add(new ObjetoBTest("objeto 2"));
    listaObjetos.add(new ObjetoBTest("objeto 3"));
    prueba.setListaObjetosAnidados(listaObjetos);
    return prueba;
  }
}

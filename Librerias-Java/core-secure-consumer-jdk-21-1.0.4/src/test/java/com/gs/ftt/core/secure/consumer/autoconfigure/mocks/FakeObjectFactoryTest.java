package com.gs.ftt.core.secure.consumer.autoconfigure.mocks;

import com.gs.ftt.cipher.model.Access;
import org.apache.avro.util.Utf8;

import java.util.ArrayList;
import java.util.List;

public class FakeObjectFactoryTest {

  public static Access getAccess(){
    Access access = new Access();
    access.setAccessId("AccessId");
    access.setPrivateAccess("MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDO5vlYYFW1D8QrW7vc4jFxLav0ECJpT2DHaMc8fMnonO+6gX9qiwcWW/PglUDvzADtWjx5XqZXJjodVAiSa3xW5tuhSqGD+YLnT9QJ7k2P+8QV9MowWudmngpIixSCygoSp86QcKehPcdnAHpdUyBh1WAgrcXX5B7orAkDgKjlv9IhiSjzOiw6mGO4/dggn7lSMXojph/dimjyDbDWxTGJKYUUUM7K8NJnllexZrAa2RRB6QHVc0hAgcqLFimdVaQQPX/U3MJUAOFgHRFa348jOzJe8f4Vw+2mxaHm0Xq8r7M9y7vlJGJ6k7XQ8AjRez9cQCd1Cie6aUGR8769keGXAgMBAAECggEAALDo/iELZTppE496znKOKP2yLa/BhWKkfL59P0HKaLAKfWklyZytZ85lK9nZCiu3rOMV/M+gJKzeSxTm0ZSvLCaFhzQgTdZacycldSWTNCIlPAlN0EjZrbdP3TLSwghGKGLILj3pbOc+rIyfLVMFTm65HwY1j6PceXw2ynU3P1eMPGh84cTet9OQyf3l+xDYdQJ8sjOZin1u+XuBMbJ0ERzuowzTcaABbzxHKPgoPxqFr4SU6Ur4wO9a33yo5HngW+wZ/o35u49Yq3TXQpxt7dDd1Ig9XqewETHABdQZ5b2YLGEfTWozJYvgFLfFFvwvM7L7iHQ2aSMY1PN/0Oq64QKBgQDP8x+mRWI1IRZV588i4twN7ytvD7r1N70yM6MfD7+fyc9bu5kuDNnuXjWAqXlDVERpje0LOkRWyldNyZtSXZQPxqQQ5dW5DCklY5t9hIWVrxqtKkfM8TL6w6OcQ7iX/d+qyJiclRmPJp2FOaz703rvhFDarr12WSjT/S1ebPzNmQKBgQD+tePOIsFMcayXrVkeKwV5AWnrgd1g5AkySbPNNtq5hdOyw8HyhX7vfbr+hNwR7DT4x59Gqko94M8Mp0dg8RBEY/kn6bJbjWmA9Pz7ssak9i6xeE4J7c6R7Yc9ojyfNWd0hi0xXoVk+ZSiUSfJBTTtfiXbpYxLQCxEI0LZ18XGrwKBgQCujCKKzD6M3gMDhJpHbCjNwW2xwYBqiKjUVKedUPjFxP26wBLppnvfK1C5eIeCzl7GQw0vmW73cswpTQqE7mtzeocIcAMfWmfHLH69stj2NY6sv4qZKfRirIjOh8GQQtbVYZ9H/5b+o6kgxLLAhljwZx3/ESGTD2/H0QGd+tmQMQKBgAlmx1DNgZsDux4iHN77MYmE3tb9hSFVaW18wPE7LBma8fRwO1FrUgMe/e71EnZq5I2mOJ/QG0trZ9kMt5rBaxtLIWAyxQ2SC6nh4RCdSa2/FHwid6bwKybBwLMqsNgjjX0Ekth2p6/RcoYHPtOxqIF3nYgc9S+136xoLMiDqV4rAoGBALGkSlMO0cyIRZYkrPhlR2/cYCIqeDD3ipEvSzO/fFcL+zXIKPSyNQkOkch4zvJaG92jRUc8xAr5/QK64idt1xcoEkyEoA2iDriVQmZ2npgtPB4mk1pKYanef5AUHTsLcAqYtpc44BYQkhvL4cjcPoBJLnh9L4KsKCa6Z7murGwc");
    access.setPublicAccess("MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAzub5WGBVtQ/EK1u73OIxcS2r9BAiaU9gx2jHPHzJ6JzvuoF/aosHFlvz4JVA78wA7Vo8eV6mVyY6HVQIkmt8VubboUqhg/mC50/UCe5Nj/vEFfTKMFrnZp4KSIsUgsoKEqfOkHCnoT3HZwB6XVMgYdVgIK3F1+Qe6KwJA4Co5b/SIYko8zosOphjuP3YIJ+5UjF6I6Yf3Ypo8g2w1sUxiSmFFFDOyvDSZ5ZXsWawGtkUQekB1XNIQIHKixYpnVWkED1/1NzCVADhYB0RWt+PIzsyXvH+FcPtpsWh5tF6vK+zPcu75SRiepO10PAI0Xs/XEAndQonumlBkfO+vZHhlwIDAQAB");
    access.setSymetricCode("B4DD69506524C0A81E4BF3EF8D591CE8127AFFE3CCC9B6604548D27A032035AA");
    access.setAuthenticationHashCode("GxnJ/cqLnhrhWzEmBNC/NCf2UTl4OYdGPtxKPomuutY=");
    access.setInitializationVector("92AB0749B63911A3EEA72581A84CE15E");
    access.setKey("2DE79D2320F5585D68CE47882AE256D6");
    access.setTweak("CBD09280979564");
    access.setAlphabet("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_");
    return access;
  }


  public static ObjetoATest getObject(){
    ObjetoATest prueba = new ObjetoATest();

    prueba.setCadena(new Utf8("cadena cifrada"));
    prueba.setClaro(new Utf8("cadena en claro"));
    prueba.setNullString(null);
    prueba.setEmptyString(new Utf8(""));

    prueba.setEmptyList(new ArrayList<>());

    List<CharSequence> listaCadenas = new ArrayList<>();
    listaCadenas.add(new Utf8("cadena 1"));
    listaCadenas.add(new Utf8("cadena 2"));
    listaCadenas.add(new Utf8("cadena 3"));
    prueba.setCadenas(listaCadenas);

    List<CharSequence> listaCadenasNull = new ArrayList<>();
    listaCadenasNull.add(new Utf8("cadena mixed 1"));
    listaCadenasNull.add(new Utf8(""));
    listaCadenasNull.add(null);
    prueba.setListStringMixedNulls(listaCadenasNull);

    List<ObjetoBTest> listaObjectsNull = new ArrayList<>();
    listaObjectsNull.add(new ObjetoBTest(new Utf8("object mixed 1")));
    listaObjectsNull.add(null);
    listaObjectsNull.add(null);
    prueba.setListObjectMixedNulls(listaObjectsNull);

    List<ObjetoBTest> listNulls = new ArrayList<>();
    listNulls.add(null);
    listNulls.add(null);
    listNulls.add(null);
    prueba.setListOfNulls(listNulls);

    ObjetoBTest objetoB = new ObjetoBTest(new Utf8("anidado 1"));

    prueba.setAnidado(objetoB);

    List<ObjetoBTest> listaObjetos = new ArrayList<>();
    listaObjetos.add(new ObjetoBTest(new Utf8("objeto 1")));
    listaObjetos.add(new ObjetoBTest(new Utf8("objeto 2")));
    listaObjetos.add(new ObjetoBTest(new Utf8("objeto 3")));
    prueba.setListaObjetosAnidados(listaObjetos);
    return prueba;
  }
}

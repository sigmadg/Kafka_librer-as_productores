package com.gs.ftt.cipher.common;


import com.gs.ftt.cipher.algorithms.aes.AesCipherTool;
import com.gs.ftt.cipher.exception.CryptoException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.TestPropertySource;

import javax.crypto.Cipher;
import java.lang.reflect.Field;

import com.gs.ftt.cipher.exception.CryptoException;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

@SpringBootTest(classes = {PropertiesUtil.class})
public class ObjectCipherTest {

  @Test
  public void testSetField() throws NoSuchFieldException {
    ObjetoATest prueba = new ObjetoATest();
    prueba.setCadena("angel");
    Field nombre = ObjetoATest.class.getDeclaredField("cadena");
    FieldAccessUtil.setField(nombre, prueba, "otroNombre");
    Assertions.assertThat(prueba.getCadena()).isEqualTo("otroNombre");
  }

  @Test
  void testUnsupportedObject(){
    String llaveSimetrica = "eaaWjmky3OVAPkCSoaNrFdRbTmqhReFpa9dfUsGdztk";
    String hash = "zy7zb5mKgLNdGVQXIeEVhU1YlZwBQ+NiDrPvlYDJnrM=";
    ObjetoATest object = FakeObjectFactoryTest.getUnsupportedObject();
    AesCipherTool aesCipherTool = new AesCipherTool(llaveSimetrica, hash, Cipher.ENCRYPT_MODE);

    Assertions.assertThatExceptionOfType(CryptoException.class).isThrownBy(
        ()-> aesCipherTool.encrypt(object)
    );
  }

  //catch (IOException e) {

 /* @Test
  void testLoadPropertiesThrowsCryptoException() throws Exception {
    // Resetear el campo estático "properties"
    Field field = PropertiesUtil.class.getDeclaredField("properties");
    field.setAccessible(true);
    field.set(null, null);

    // Simular que cualquier creación de ClassPathResource lanza IOException
    try (MockedConstruction<ClassPathResource> mocked =
                 mockConstruction(ClassPathResource.class,
                         (mock, context) -> when(mock.getInputStream()).thenThrow(new IOException("Simulated IO error")))) {

      assertThatExceptionOfType(CryptoException.class)
              .isThrownBy(() -> PropertiesUtil.getProperty("clave.inexistente"))
              .withMessage("Error loading properties");
    }
  }
*/

  @Test
  void testLoadPropertiesThrowsCryptoException() throws Exception {
    // Resetear el campo estático "properties"
    Field field = PropertiesUtil.class.getDeclaredField("properties");
    field.setAccessible(true);
    field.set(null, null);

    // Simular que cualquier creación de ClassPathResource lanza IOException
    try (MockedConstruction<ClassPathResource> mocked =
                 mockConstruction(ClassPathResource.class,
                         (mock, context) -> when(mock.getInputStream()).thenThrow(new IOException("Simulated IO error")))) {

      assertThatExceptionOfType(CryptoException.class)
              .isThrownBy(() -> PropertiesUtil.getProperty("clave.inexistente"))
              .withMessage("Error loading properties securely");
    }
  }



}

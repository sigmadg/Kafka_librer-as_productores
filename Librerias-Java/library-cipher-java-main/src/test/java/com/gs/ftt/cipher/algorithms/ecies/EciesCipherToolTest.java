package com.gs.ftt.cipher.algorithms.ecies;

import com.gs.ftt.cipher.common.FakeObjectFactoryTest;
import com.gs.ftt.cipher.common.ObjetoATest;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.Cipher;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class EciesCipherToolTest {

  private String llavePublica = "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAErA4DrAAkdGxGCYr0FdLU2FHPhYuQldJcpDUPkXHADxx9ziE0OfF0cbuuXU3f4vWMcpGL3M1Ey1o5CeWBs1aQoQ=";

  private String llavePrivada = "MEECAQAwEwYHKoZIzj0CAQYIKoZIzj0DAQcEJzAlAgEBBCCYuMqC2jSHNELWRDz3ns70Xn0mc8c3nupjhd/jviCDpw=";

  @Test
  void testBadDecrypt(){
    EciesCipher decrypt = new EciesCipher(llavePrivada, Cipher.DECRYPT_MODE);
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()->decrypt.apply("not encrypted"));
  }

  @Test
  void testBadCryptoMode(){
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()->new EciesCipherTool(llavePrivada, -1));
  }

  @Test
  void testInvalidKeys(){
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()->new EciesCipherTool("llavePrivada", -1));
  }

  @Test
  void testConcurrencia(){
    EciesCipher cipher = new EciesCipher(llavePublica, Cipher.ENCRYPT_MODE);
    List<Thread> threads = new ArrayList<>();

    for (int i = 0; i < 100; i++) {
      threads.add(new Thread(() -> cipher.apply("ESTO ES UNA PRUBA")));
    }

    for (int i = 0; i < 100; i++) {
      threads.get(i).start();
    }
  }

  @Test
  void pruebaTestConcurrencia() throws InterruptedException {
    EciesCipher cipher = new EciesCipher(llavePublica, Cipher.ENCRYPT_MODE);
    ExecutorService executorService = Executors.newFixedThreadPool(5);
    List<Callable<Object>> callableTasks = new ArrayList<>();
    
    for(int i = 0; i < 100; i++){
      callableTasks.add(
          Executors.callable(new Runnable() {
            @Override
            public void run() {
              cipher.apply("Prueba");
            }
          })
      );
    }

    List<Future<Object>> futures = executorService.invokeAll(callableTasks);
    executorService.shutdown();
  }

  // Método de clonación usando serialización Java
  private static <T extends Serializable> T deepClone(T object) throws IOException, ClassNotFoundException {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    ObjectOutputStream oos = new ObjectOutputStream(baos);
    oos.writeObject(object);
    
    ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
    ObjectInputStream ois = new ObjectInputStream(bais);
    return (T) ois.readObject();
  }

  @Test
  void testEncrypt_ValidObject_ShouldEncryptFields() throws IOException, ClassNotFoundException {
    // Arrange
    EciesCipherTool encryptTool = new EciesCipherTool(llavePublica, Cipher.ENCRYPT_MODE);
    ObjetoATest objeto = FakeObjectFactoryTest.getObject();
    
    // Guardar valores originales manualmente
    String originalValue = objeto.getCadena(); // Ajustar según los campos de ObjetoATest
    
    // Act
    encryptTool.encrypt(objeto);

    // Assert
    Assertions.assertThat(objeto.getCadena()).isNotEqualTo(originalValue);
  }

  @Test
  void testEncrypt_NullObject_ShouldHandleGracefully() {
    // Arrange
    EciesCipherTool encryptTool = new EciesCipherTool(llavePublica, Cipher.ENCRYPT_MODE);

    // Act & Assert
    Assertions.assertThatCode(() -> encryptTool.encrypt(null))
            .doesNotThrowAnyException();
  }

  @Test
  void testDecrypt_ValidEncryptedObject_ShouldRestoreOriginalValues() throws IOException, ClassNotFoundException {
    // Arrange
    EciesCipherTool encryptTool = new EciesCipherTool(llavePublica, Cipher.ENCRYPT_MODE);
    EciesCipherTool decryptTool = new EciesCipherTool(llavePrivada, Cipher.DECRYPT_MODE);

    ObjetoATest objeto = FakeObjectFactoryTest.getObject();
    
    // Guardar valores originales manualmente
    String originalValue = objeto.getCadena();

    // Primero cifrar
    encryptTool.encrypt(objeto);

    // Act - Ahora descifrar
    decryptTool.decrypt(objeto);

    // Assert
    Assertions.assertThat(objeto.getCadena()).isEqualTo(originalValue);
  }

  @Test
  void testDecrypt_InvalidEncryptedData_ShouldThrowCryptoException() {
    // Arrange
    EciesCipherTool decryptTool = new EciesCipherTool(llavePrivada, Cipher.DECRYPT_MODE);
    ObjetoATest objeto = FakeObjectFactoryTest.getObject();

    // Act & Assert
    Assertions.assertThatExceptionOfType(CryptoException.class)
            .isThrownBy(() -> decryptTool.decrypt(objeto))
            .withMessageContaining("unable to process block");
  }
}
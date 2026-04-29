package com.gs.ftt.cipher.algorithms.aes.gcm;

import com.gs.ftt.cipher.common.ObjectAesGcmTest;
import com.gs.ftt.cipher.common.PropertiesUtil;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import javax.crypto.Cipher;
import java.io.*;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@ExtendWith(MockitoExtension.class)
@SpringBootTest(classes = {PropertiesUtil.class})
public class AesGcmCipherToolTest {

  String llaveSimetrica = "eaaWjmky3OVAPkCSoaNrFdRbTmqhReFpa9dfUsGdztk";
  String hash = "zy7zb5mKgLNdGVQXIeEVhU1YlZwBQ+NiDrPvlYDJnrM=";

  // Método de clonación usando serialización Java
  private static <T extends Serializable> T deepClone(T object) {
    try {
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ObjectOutputStream oos = new ObjectOutputStream(baos);
      oos.writeObject(object);
      oos.close();
      
      ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
      ObjectInputStream ois = new ObjectInputStream(bais);
      T cloned = (T) ois.readObject();
      ois.close();
      
      return cloned;
    } catch (IOException | ClassNotFoundException e) {
      throw new RuntimeException("Error al clonar objeto", e);
    }
  }

  @Test
  void testEncryptDecryptGcm() {
    AesGcmTool aesCipherTool = new AesGcmTool(llaveSimetrica, hash, Cipher.ENCRYPT_MODE);
    ObjectAesGcmTest prueba = new ObjectAesGcmTest("Prueba");

    // Guardar valor original manualmente
    String originalValue = prueba.getCadena();
    
    aesCipherTool.encrypt(prueba);
    log.info("ENCRYPT {}", prueba.toString());

    // Verificar que el valor se cifró
    Assertions.assertThat(prueba.getCadena()).isNotEqualTo(originalValue);

    AesGcmTool decrypt = new AesGcmTool(llaveSimetrica, hash, Cipher.DECRYPT_MODE);
    decrypt.decrypt(prueba);
    log.info("DECRYPT {}", prueba.toString());

    // Verificar que el valor se descifró correctamente
    Assertions.assertThat(prueba.getCadena()).isEqualTo(originalValue);
  }

  @Test
  void testEncryptDecrypt() {
    AesGcmTool aesCipherTool = new AesGcmTool(llaveSimetrica, hash, Cipher.ENCRYPT_MODE);
    ObjectAesGcmTest prueba = new ObjectAesGcmTest("Prueba");
    
    // Guardar valor original manualmente
    String originalValue = prueba.getCadena();
    
    aesCipherTool.encrypt(prueba);
    log.info("ENCRYPT {}", prueba.toString());

    // Verificar que el valor se cifró
    Assertions.assertThat(prueba.getCadena()).isNotEqualTo(originalValue);

    AesGcmTool decrypt = new AesGcmTool(llaveSimetrica, hash, Cipher.DECRYPT_MODE);
    decrypt.decrypt(prueba);

    // Verificar que el valor se descifró correctamente
    Assertions.assertThat(prueba.getCadena()).isEqualTo(originalValue);
  }

  @Test
  void testBadCryptoMode() {
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(() -> new AesGcmTool(llaveSimetrica, hash, -1));
  }

  void pruebaTestConcurrencia(){
    AesGcmObjectCipher cipher = new AesGcmObjectCipher(llaveSimetrica, hash, Cipher.ENCRYPT_MODE);

    ExecutorService executorService = Executors.newFixedThreadPool(5);

    List<Callable<Object>> callableTasks = new ArrayList<>();
    for(int i = 0; i < 999999; i++){
      callableTasks.add(
          Executors.callable(new Runnable() {
            @Override
            public void run() {
              cipher.apply("Prueba");
            }
          })
      );
    }

    executorService.shutdown();
  }

  @Test
  void testConcurrencia() {
    AesGcmObjectCipher cipher = new AesGcmObjectCipher(llaveSimetrica, hash, Cipher.ENCRYPT_MODE);

    List<Thread> threads = new ArrayList<>();

    for (int i = 0; i < 16; i++) {
      threads.add(new Thread(() -> cipher.apply("ESTO ES UNA PRUBE")));
    }

    for (int i = 0; i < 16; i++) {
      threads.get(i).start();
    }
  }

  @Test
  void testEncryptException() {
    // Clave inválida (muy corta) para que Cipher falle en init()
    String llaveInvalida = "AAAA";
    AesGcmObjectCipher cipher = new AesGcmObjectCipher(llaveInvalida, hash, Cipher.ENCRYPT_MODE);

    Assertions.assertThatThrownBy(() -> cipher.encrypt("Prueba".getBytes()))
            .isInstanceOf(CryptoException.class)
            .hasMessageContaining("Error al cifrar con AES");
  }

  @Test
  void testDecryptErrorLength() {
    AesGcmObjectCipher cipher = new AesGcmObjectCipher(llaveSimetrica, hash, Cipher.DECRYPT_MODE);

    // Menos bytes que el tamaño mínimo del IV para cubrir esa condición
    byte[] pocosBytes = new byte[]{1, 2, 3, 4};

    Assertions.assertThatThrownBy(() -> cipher.decrypt(pocosBytes))
            .isInstanceOf(CryptoException.class)
            .hasMessageContaining("No tiene bytes para descifrar");
  }

  @Test
  void testDecryptException() {
    AesGcmObjectCipher cipher = new AesGcmObjectCipher(llaveSimetrica, hash, Cipher.DECRYPT_MODE);

    // Forzamos un bloque inválido para que falle en doFinal()
    SecureRandom random = new SecureRandom();
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);

    Assertions.assertThatThrownBy(() -> cipher.decrypt(bytes))
            .isInstanceOf(CryptoException.class)
            .hasMessageContaining("Error al decifrar con AES/GCM");
  }
}
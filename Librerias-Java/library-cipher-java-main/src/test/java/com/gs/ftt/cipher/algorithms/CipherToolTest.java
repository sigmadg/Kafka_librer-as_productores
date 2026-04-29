package com.gs.ftt.cipher.algorithms;

import com.gs.ftt.cipher.CipherTool;
import com.gs.ftt.cipher.common.ContactoDtoTest;
import com.gs.ftt.cipher.common.PropertiesUtil;
import com.gs.ftt.cipher.model.Access;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import javax.crypto.Cipher;

@ExtendWith(MockitoExtension.class)
@SpringBootTest(classes = {PropertiesUtil.class})
public class CipherToolTest {

  String llavePrivada = "MIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQDmLvEx+7FqIjxF+Qk+4w/virqAF22DgE8j8efJ9+M" +
      "WEiA69R9Z3QxxACCdjcV9pGIK39Xm8UnqMr8HMxHGKzYRRPsEc9YFM11B94mnQbO4Hpj3wJW6cpDWyNRN3Z+yNwpmbIfqCBksUaIUY39y42zf" +
      "h+ehjt6sJbDZ460EzgD5AYJSzm7krRgsPsEXiL8I5DbIp/BJWKNH7OeUJM6IDLoRaiDiGCwh0tVfU1Q21baoWkmxxpgpLGs4LfNEEAAEeea5" +
      "V/4LCcyTXMM+jjQiXa80K856H2VM8oMEyPJgHLC7tRuaukLOZ3J2z3dKQzK8e0vO3pLwRc1XXpb69d9WxVVlAgMBAAECggEAMr+su7ljLyQnJ" +
      "8I1MKE9FTH/1lfT9Ecoq6Mc2GGHtoj+hCEg7V4X7R37EuF75iyE1SLudQFDq5fOmBbBV3CVdg9ATIYBbJobeHzL441Pw0szrIPQPxAdMM2MSTK" +
      "Qj+kkqNpKyOVKL4Q7+MTLB5hum4XKIstt+oRAznks3z9P5ZXtg63NNBYVJ1wAFk5J40H3KfY2PHywXeBfKD3jMY7DqU68RkbAqsLH129Nka" +
      "eFpUsT6WlUtPZlV2MKKuo7bLjfzu1j+pWXDmcU23AM6G6jyttnOsi9YUZ5Y+h8ohgc493eXg0ne/RIqP9euV5qbGI2Pq3cD7fqz5Ghp4lR" +
      "N5m07QKBgQD5AXzxeR8YtArBY0U3PvMbHDJLLRtEW1ve2Iis/FMMfWyG/Nh4Ij3vAQx+/756peRzgpIw0XRAirceUV7FlCHyAJAe3SBzJm" +
      "XSSVsDzH2QRyOwl4C3ag167WTf4/Ls6+3rXeN9ss/fxLqViwgb4TEain+aGcu7Q+usqi/eMb15pwKBgQDsphvO2gku8dAwNY8yydIGLwNY" +
      "jvGvLJ6xll3vWCH6HcpMeEkqToFPtm+1AWxBXRKLUb/fqCw1/DYwSFBX0LQl+t0LvUDu6IGX/TW758BnC4UhOwNPydg+2W9dyrEJx0KfPT" +
      "gwXhcFkiLrRBL2fYSB3aktbkfZkPguqqefk24CEwKBgQC7U0JCiwM422FoAR12JVZQY9L2OTXVJAGmUTHpKV30/Hpjxt226tO69QgIlq8e" +
      "p6SIvYbrUPdrArAmD8MDUqCC5aeGgIZD+nQJUgQ1hGZF3y7bT+6WjSMdAnCr+lmroQX41kYpLxcxWVeg3to31x7Qv7alIJjjBYLL/7BJMR" +
      "RA6wKBgQCISXW0YC9vwMWkLgRFPKPe+c5UfyZDO1A9eBqrD7epouRxu8hvO/0O2kNlG+erkR1v7OmytdiYUqMmlU7n9AL76IjLDPhLXs3b" +
      "qXD7wZE2BxVpuOHEXrtSHskbW/MvbXk52fj1KgraI3pGwdKl8E2SuQSIbH2ml+3GenPE3BQ7zwKBgQCneuGdNJ5wg2XzZ+T6jJf475ER9n" +
      "ASfz7PVpkuZUJu5+odhWXdcCVKCCzt50FLptHNNDYoYeIeORfWvmZunfOutU25YU5feGJjAvbme6pTijNrPjbs0J5HGymVLXTirWH+R4Ng" +
      "AdOqMBQYzfHoz34a0aPelV5MJkmOPXbO3HneJg==";
  String llavePublica = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA5i7xMfuxaiI8RfkJPuMP74q6gBdtg4BPI/HnyffjFhIgOvUf" +
      "Wd0McQAgnY3FfaRiCt/V5vFJ6jK/BzMRxis2EUT7BHPWBTNdQfeJp0GzuB6Y98CVunKQ1sjUTd2fsjcKZmyH6ggZLFGiFGN/cuNs34fnoY7" +
      "erCWw2eOtBM4A+QGCUs5u5K0YLD7BF4i/COQ2yKfwSVijR+znlCTOiAy6EWog4hgsIdLVX1NUNtW2qFpJscaYKSxrOC3zRBAABHnmuVf+C" +
      "wnMk1zDPo40Il2vNCvOeh9lTPKDBMjyYBywu7UbmrpCzmdyds93SkMyvHtLzt6S8EXNV16W+vXfVsVVZQIDAQAB";
  String llaveSimetrica = "eaaWjmky3OVAPkCSoaNrFdRbTmqhReFpa9dfUsGdztk";
  String hash = "zy7zb5mKgLNdGVQXIeEVhU1YlZwBQ+NiDrPvlYDJnrM=";

  Access access = Access.builder()
      .privateAccess(llavePrivada)
      .publicAccess(llavePublica)
      .symmetricCode(llaveSimetrica)
      .authenticationHashCode(hash)
      .build();


  /*@Test
  void testEncryptDecrypt(){

    ContactoDtoTest original = ContactoDtoTest.builder()
        .correo("maintainer@webmaster.com")
        .numeroTelefono("55215339926")
        .build();

    ContactoDtoTest prueba = ContactoDtoTest.builder()
        .correo("maintainer@webmaster.com")
        .numeroTelefono("55215339926")
        .build();


    CipherTool encrypt = new CipherTool(access, Cipher.ENCRYPT_MODE);

    encrypt.encrypt(prueba);


    CipherTool decrypt = new CipherTool(access, Cipher.DECRYPT_MODE);

    decrypt.decrypt(prueba);

    Assertions.assertThat(prueba).usingRecursiveComparison().isEqualTo(original);
  }
*/

    @Test
    void testDecrypt_ValidEncryptedObject_ShouldRestoreOriginalValues() {
        // Arrange
        ContactoDtoTest original = ContactoDtoTest.builder()
                .correo("maintainer@webmaster.com")
                .numeroTelefono("55215339926")
                .build();

        ContactoDtoTest objeto = ContactoDtoTest.builder()
                .correo("maintainer@webmaster.com")
                .numeroTelefono("55215339926")
                .build();

        CipherTool encryptTool = new CipherTool(access, Cipher.ENCRYPT_MODE);
        CipherTool decryptTool = new CipherTool(access, Cipher.DECRYPT_MODE);

        // Primero cifrar
        encryptTool.encrypt(objeto);

        // Act - Descifrar
        decryptTool.decrypt(objeto);

        // Assert
        Assertions.assertThat(objeto).usingRecursiveComparison().isEqualTo(original);
    }

    @Test
    void testDecrypt_NullObject_ShouldHandleGracefully() {
        // Arrange
        CipherTool decryptTool = new CipherTool(access, Cipher.DECRYPT_MODE);

        // Act & Assert
        Assertions.assertThatCode(() -> decryptTool.decrypt(null))
                .doesNotThrowAnyException();
    }

    @Test
    void testDecrypt_ObjectWithNullFields_ShouldHandleCorrectly() {
        // Arrange
        ContactoDtoTest objeto = ContactoDtoTest.builder()
                .correo(null)
                .numeroTelefono(null)
                .build();

        CipherTool decryptTool = new CipherTool(access, Cipher.DECRYPT_MODE);

        // Act & Assert
        Assertions.assertThatCode(() -> decryptTool.decrypt(objeto))
                .doesNotThrowAnyException();
    }

    @Test
    void testDecrypt_ObjectWithEmptyFields_ShouldHandleCorrectly() {
        // Arrange
        ContactoDtoTest original = ContactoDtoTest.builder()
                .correo("")
                .numeroTelefono("")
                .build();

        ContactoDtoTest objeto = ContactoDtoTest.builder()
                .correo("")
                .numeroTelefono("")
                .build();

        CipherTool encryptTool = new CipherTool(access, Cipher.ENCRYPT_MODE);
        CipherTool decryptTool = new CipherTool(access, Cipher.DECRYPT_MODE);

        // Cifrar y descifrar
        encryptTool.encrypt(objeto);
        decryptTool.decrypt(objeto);

        // Assert
        Assertions.assertThat(objeto).usingRecursiveComparison().isEqualTo(original);
    }

    @Test
    void testDecrypt_InvalidEncryptedData_ShouldThrowCryptoException() {
        // Arrange
        ContactoDtoTest objeto = ContactoDtoTest.builder()
                .correo("datos_invalidos_no_cifrados")
                .numeroTelefono("otro_dato_invalido")
                .build();

        CipherTool decryptTool = new CipherTool(access, Cipher.DECRYPT_MODE);

        // Act & Assert
        Assertions.assertThatExceptionOfType(Exception.class)
                .isThrownBy(() -> decryptTool.decrypt(objeto));
    }

    @Test
    void testDecrypt_MultipleCalls_ShouldWorkConsistently() {
        // Arrange
        ContactoDtoTest original = ContactoDtoTest.builder()
                .correo("test@example.com")
                .numeroTelefono("1234567890")
                .build();

        ContactoDtoTest objeto1 = ContactoDtoTest.builder()
                .correo("test@example.com")
                .numeroTelefono("1234567890")
                .build();

        ContactoDtoTest objeto2 = ContactoDtoTest.builder()
                .correo("test@example.com")
                .numeroTelefono("1234567890")
                .build();

        CipherTool encryptTool = new CipherTool(access, Cipher.ENCRYPT_MODE);
        CipherTool decryptTool = new CipherTool(access, Cipher.DECRYPT_MODE);

        // Act - Cifrar ambos objetos
        encryptTool.encrypt(objeto1);
        encryptTool.encrypt(objeto2);

        // Descifrar ambos objetos
        decryptTool.decrypt(objeto1);
        decryptTool.decrypt(objeto2);

        // Assert
        Assertions.assertThat(objeto1).usingRecursiveComparison().isEqualTo(original);
        Assertions.assertThat(objeto2).usingRecursiveComparison().isEqualTo(original);
        Assertions.assertThat(objeto1).usingRecursiveComparison().isEqualTo(objeto2);
    }
}

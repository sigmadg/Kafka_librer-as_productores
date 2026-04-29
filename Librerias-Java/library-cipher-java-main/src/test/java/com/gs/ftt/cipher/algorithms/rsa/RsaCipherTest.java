package com.gs.ftt.cipher.algorithms.rsa;


import com.gs.ftt.cipher.common.FieldAccessUtil;

import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import java.lang.reflect.Field;
import java.security.*;
import java.util.ArrayList;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@Slf4j
@ExtendWith(MockitoExtension.class)
public class RsaCipherTest {

  private String llavePublica = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2LP2v58uVw7iH/bYFSZnl8HOy3VBM1u" +
      "+/GFOuwBnMT" +
      "KoZ/B3s8RQPDB+YTVM9TpIuMe9QasmrcaVp3DLa2ekVsTKSqPvMrLsvsorY8dESX1IqinSWjX7NCLZjf+pDK2FV81UfFdalInwh" +
      "8RJUkh+ekScdfmz3noLyvK8gHPCTlVvdf6drWDZzTYttjy2wsN2shIpgZ6PTWy4s1213SRJPvXa98MV3O3XYEqHAlCL6kUo0uSL" +
      "iLr0TUqcByRbC/z8N8CdrRmX5YBk/C3ll1oJG9c5xGw36y6IfXz3IGaUwxiOct/5QXUxWdNqieRjmOZ9OH1V169qpVFudnpAUYYGZQIDAQAB";

  private String llavePrivada = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQDYs/a" +
      "/ny5XDuIf9tgVJmeXwc7LdUEzW778YU67AGcxMqhn8HezxFA8MH5hNUz1Oki4x71BqyatxpWncMtrZ6RWxMpKo+8ysuy+yitjx0RJfUiqKd" +
      "JaNfs0ItmN/6kMrYVXzVR8V1qUifCHxElSSH56RJx1+bPeegvK8ryAc8JOVW91/p2tYNnNNi22PLbCw3ayEimBno9NbLizXbXdJEk+9dr" +
      "3wxXc7ddgSocCUIvqRSjS5IuIuvRNSpwHJFsL/Pw3wJ2tGZflgGT8LeWXWgkb1znEbDfrLoh9fPcgZpTDGI5y3/lBdTFZ02qJ5GOY5n0" +
      "4fVXXr2qlUW52ekBRhgZlAgMBAAECggEAFbNBzpMPZibmpHpIzadkoMkG3w9tGcpCcA4DfwztiHrw68WkCwOp4Dkf8raOcBEn1p8j19" +
      "defnDgLB4KtMTya0D2G+7aJWrO89UVbr612yEZXXbmKmP09ZXW0NYs9MjMjUwRvYjW2ICOrl3M1NlPFwnXXCYG6cyxcR+JGljdOJA89" +
      "A6cyg4JeJ6YtnGV1EgoGVleWBk5ILumY1F9x6kQ8MUY2+eyroNwvSk6Puk90JmUk3YS8aqE6VAzUicOlb93a8xdBO6uASTFgMj0MbP7Id" +
      "HObjMtN+ie51hWlDBN5upSWh3WQcXNtDFAKB8RqjtsvG/UuM/ScH6VJUC8bI7eGQKBgQDwj3qPdQc9h8IbOfsCW24Y8Hzs0nbreH3tah4YH" +
      "pd1xNf/Wu22vcUcskKcnhsnmdLAqvn6y2mKjA+5KxgRL77UTMHa+6WXSgdcsPuk1qtuxKI1B2Y+ja/Q+nleZnYbXWHTSdaAD74EL3Fxy6C" +
      "FjViLepLLxRQCE6NfvR+6PjatWQKBgQDmnH7anZ8mp+0y3seC2V+/PK8QBXKfxFLzxxfX+jgJxdlpyX7Wrs+p/XtakDrJIIAXgVObpIUk" +
      "/Xu7VySDU6d2Fug4ktzyOuDMPRi5FhpR/Q/ahYy7BG0pKbwWi7MrZuUSbHb70W58YZwv8dCvWbuavWWOBEUX6FhcdDdrWmuD7QKBgAlYa" +
      "Zh9IWTgi0fnfrretm49mXzRyFDpg2rfvn+NYLDwjrua2rVItgmhWzkeY0usjCVz/vYhRN5fBpVY+TxhsHYq7TUGpa408AhHz97dgBdziC" +
      "GrQeuYMYZa1LA4Jsp1XEGLEswy0Fz1QuD62ieWECSLBHzqERbrkGM9w6fGlvUxAoGBAJHjpwy+cpSN360y6pyIz923kjhceetA1AmMhjU" +
      "IArOMCsK1yhwecxljVsowPEBI4z/7fN0V83U3NzOJKXw7S9GVJEvF/Sjwvo32iNFufjAoHANuQV1+q2BDGs5YinyGl5xUKeGc2Hyvc5OR" +
      "Myf7aIe4EasKYHuDbYLvsq+jgCjxAoGAd53SeIz/KdEEyNjgVLeZTzDG2dfCcjeQvpGZWPPA22CFY/qoSJeOy+xW3/Eq7ZoED7HCcglfCW" +
      "SGAqrqxG/Nj/4oLudyhey9b6MktwAVIEvqmCatHMxMM+3dGRJs2b/TLmUxRKGmPW0aTdp3LVRk2aMEBKRLmQ4L4Fzs3wRwNYY=";




  @Test
  void testBadCryptoMode(){
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()->new RsaCipherTool(llavePrivada, -1));
  }

  @Test
  void testConcurrencia(){
    RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);

    List<Thread> threads = new ArrayList<>();

    for (int i = 0; i < 1000; i++) {
      threads.add(new Thread(() -> cipher.apply("ESTO ES UNA PRUBA")));
    }

    for (int i = 0; i < 1000; i++) {
      threads.get(i).start();
    }


  }

  @Test
  void pruebaTestConcurrencia() throws InterruptedException {
    RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);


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

  @Test
  void testCleanUpRemovesCipherFromThreadLocal() throws Exception {
    // Mock del Cipher
    Cipher mockCipher = mock(Cipher.class);

    // Mock estático de KeyUtil antes de crear RsaCipher
    try (MockedStatic<KeyUtil> keyUtilMock = mockStatic(KeyUtil.class)) {
      PublicKey mockPublicKey = mock(PublicKey.class);
      keyUtilMock.when(() -> KeyUtil.createPublicKey(anyString()))
              .thenReturn(mockPublicKey);

      // Creamos el RsaCipher, ahora no lanza excepción
      RsaCipher cipher = new RsaCipher("clavePublicaEjemplo", Cipher.ENCRYPT_MODE);

      // Accedemos a cipherStore con reflexión
      Field field = RsaCipher.class.getDeclaredField("cipherStore");
      field.setAccessible(true);

      @SuppressWarnings("unchecked")
      ThreadLocal<Cipher> cipherStore = (ThreadLocal<Cipher>) field.get(cipher);

      // Seteamos manualmente el Cipher mock en el ThreadLocal
      cipherStore.set(mockCipher);

      // Verificamos que realmente se haya seteado
      Assertions.assertThat(cipherStore.get()).isNotNull();

      // Llamamos a cleanUp
      cipher.cleanUp();

      // Verificamos que se haya removido
      Assertions.assertThat(cipherStore.get()).isNull();
    }
  }

  @Test
  void testEncryptCharArrayThrowsCryptoExceptionOnBadPadding() throws Exception {
    Cipher mockCipher = mock(Cipher.class);
    when(mockCipher.doFinal(any())).thenThrow(new BadPaddingException("Bad padding"));

    try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class)) {
      cipherMockedStatic.when(() -> Cipher.getInstance(anyString()))
              .thenReturn(mockCipher);

      RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);

      char[] input = "mensaje".toCharArray();

      Assertions.assertThatThrownBy(() -> cipher.encryptString(input))
              .isInstanceOf(CryptoException.class)
              .hasMessage("Bad padding");

      // Verifica que el arreglo haya sido limpiado
      for (char c : input) {
        Assertions.assertThat(c).isEqualTo('\0');
      }
    }
  }



  @Test
  void testInitCipherThrowsCryptoExceptionForNoSuchAlgorithm() {
    try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class)) {
      cipherMockedStatic.when(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"))
              .thenThrow(new NoSuchAlgorithmException("Algoritmo inválido"));

      RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);

      Assertions.assertThatThrownBy(cipher::initCipher)
              .isInstanceOf(CryptoException.class)
              .hasMessageContaining("Algoritmo inválido");
    }
  }

  //
  @Test
  void testInitCipherThrowsCryptoExceptionForInvalidKeyOrParameter() throws Exception {
    Cipher mockCipher = mock(Cipher.class);

    // Hacemos que init lance InvalidKeyException
    doThrow(new InvalidKeyException("Llave inválida"))
            .when(mockCipher).init(anyInt(), any(PublicKey.class), any(OAEPParameterSpec.class));

    try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class);
         MockedStatic<KeyUtil> keyUtilMock = mockStatic(KeyUtil.class)) {

      PublicKey mockPublicKey = mock(PublicKey.class);
      keyUtilMock.when(() -> KeyUtil.createPublicKey(anyString()))
              .thenReturn(mockPublicKey);

      cipherMockedStatic.when(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"))
              .thenReturn(mockCipher);

      RsaCipher cipher = new RsaCipher("clavePublicaEjemplo", Cipher.ENCRYPT_MODE);

      org.assertj.core.api.Assertions.assertThatThrownBy(cipher::initCipher)
              .isInstanceOf(CryptoException.class)
              .hasMessageContaining("Llave inválida");
    }
  }

    @Test
    void testEncryptString_Success() throws Exception {
        // Preparar mocks

        Cipher mockCipher = mock(Cipher.class);
        byte[] encryptedBytes = "encrypted".getBytes();
        when(mockCipher.doFinal(any(byte[].class))).thenReturn(encryptedBytes);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class);
             MockedStatic<KeyUtil> keyUtilMock = mockStatic(KeyUtil.class);
             MockedStatic<Base64> base64Mock = mockStatic(Base64.class)) {

            // Configurar mocks
            PublicKey mockPublicKey = mock(PublicKey.class);
            keyUtilMock.when(() -> KeyUtil.createPublicKey(anyString())).thenReturn(mockPublicKey);
            cipherMockedStatic.when(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"))
                    .thenReturn(mockCipher);
            base64Mock.when(() -> Base64.encodeBase64String(encryptedBytes)).thenReturn("ZW5jcnlwdGVk");

            // Crear instancia
            RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);
            char[] input = "mensaje".toCharArray();

            // Ejecutar
            String result = cipher.encryptString(input);

            // Verificar
            Assertions.assertThat(result).isEqualTo("ZW5jcnlwdGVk");
            verify(mockCipher).init(eq(Cipher.ENCRYPT_MODE), eq(mockPublicKey), any(OAEPParameterSpec.class));
            verify(mockCipher).doFinal(any(byte[].class));

            // Verificar limpieza del array
            for (char c : input) {
                Assertions.assertThat(c).isEqualTo('\0');
            }
        }
    }

    @Test
    void testDecryptString_Success() throws Exception {
        // Preparar mocks
        Cipher mockCipher = mock(Cipher.class);
        byte[] decryptedBytes = "mensaje".getBytes();
        when(mockCipher.doFinal(any(byte[].class))).thenReturn(decryptedBytes);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class);
             MockedStatic<KeyUtil> keyUtilMock = mockStatic(KeyUtil.class);
             MockedStatic<Base64> base64Mock = mockStatic(Base64.class)) {

            // Configurar mocks
            PrivateKey mockPrivateKey = mock(PrivateKey.class);
            keyUtilMock.when(() -> KeyUtil.createPrivateKey(anyString())).thenReturn(mockPrivateKey);
            cipherMockedStatic.when(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"))
                    .thenReturn(mockCipher);
            byte[] encodedBytes = "ZW5jcnlwdGVk".getBytes();
            base64Mock.when(() -> Base64.decodeBase64("ZW5jcnlwdGVk")).thenReturn(encodedBytes);

            // Crear instancia para descifrado
            RsaCipher cipher = new RsaCipher(llavePrivada, Cipher.DECRYPT_MODE);
            char[] input = "ZW5jcnlwdGVk".toCharArray();

            // Ejecutar
            String result = cipher.encryptString(input);

            // Verificar - AQUÍ ESTÁ LA CORRECCIÓN
            Assertions.assertThat(result).isEqualTo("mensaje");
            verify(mockCipher).init(eq(Cipher.DECRYPT_MODE), eq(mockPrivateKey), any(OAEPParameterSpec.class));
            verify(mockCipher).doFinal(encodedBytes);
        }
    }

    @Test
    void testApplyString_Encryption() throws Exception {
        // Preparar mocks
        Cipher mockCipher = mock(Cipher.class);
        byte[] encryptedBytes = "encrypted".getBytes();
        when(mockCipher.doFinal(any(byte[].class))).thenReturn(encryptedBytes);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class);
             MockedStatic<KeyUtil> keyUtilMock = mockStatic(KeyUtil.class);
             MockedStatic<Base64> base64Mock = mockStatic(Base64.class)) {

            // Configurar mocks
            PublicKey mockPublicKey = mock(PublicKey.class);
            keyUtilMock.when(() -> KeyUtil.createPublicKey(anyString())).thenReturn(mockPublicKey);
            cipherMockedStatic.when(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"))
                    .thenReturn(mockCipher);
            base64Mock.when(() -> Base64.encodeBase64String(encryptedBytes)).thenReturn("ZW5jcnlwdGVk");

            // Crear instancia y ejecutar
            RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);
            String result = cipher.apply("mensaje");

            // Verificar
            Assertions.assertThat(result).isEqualTo("ZW5jcnlwdGVk");
        }
    }

    @Test
    void testApplyField_Encryption() throws Exception {
        // Preparar mocks
        Cipher mockCipher = mock(Cipher.class);
        byte[] encryptedBytes = "encrypted".getBytes();
        when(mockCipher.doFinal(any(byte[].class))).thenReturn(encryptedBytes);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class);
             MockedStatic<KeyUtil> keyUtilMock = mockStatic(KeyUtil.class);
             MockedStatic<Base64> base64Mock = mockStatic(Base64.class);
             MockedStatic<FieldAccessUtil> fieldUtilMock = mockStatic(FieldAccessUtil.class)) {

            // Configurar mocks
            PublicKey mockPublicKey = mock(PublicKey.class);
            keyUtilMock.when(() -> KeyUtil.createPublicKey(anyString())).thenReturn(mockPublicKey);
            cipherMockedStatic.when(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"))
                    .thenReturn(mockCipher);
            base64Mock.when(() -> Base64.encodeBase64String(encryptedBytes)).thenReturn("ZW5jcnlwdGVk");

            // Mock para FieldAccessUtil
            Field mockField = mock(Field.class);
            when(mockField.getName()).thenReturn("testField");
            Object testObject = new Object();

            fieldUtilMock.when(() -> FieldAccessUtil.getFieldValue(mockField, testObject))
                    .thenReturn("mensaje");

            // Crear instancia y ejecutar
            RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);
            cipher.apply(mockField, testObject);

            // Verificar
            fieldUtilMock.verify(() -> FieldAccessUtil.setField(mockField, testObject, "ZW5jcnlwdGVk"));
        }
    }


    @Test
    void testCipherReuse_SameThread() throws Exception {
        // Preparar mocks
        Cipher mockCipher = mock(Cipher.class);
        byte[] encryptedBytes1 = "encrypted1".getBytes();
        byte[] encryptedBytes2 = "encrypted2".getBytes();

        // Configurar respuestas secuenciales para doFinal
        when(mockCipher.doFinal(any(byte[].class)))
                .thenReturn(encryptedBytes1)
                .thenReturn(encryptedBytes2);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class);
             MockedStatic<KeyUtil> keyUtilMock = mockStatic(KeyUtil.class);
             MockedStatic<Base64> base64Mock = mockStatic(Base64.class)) {

            // Configurar mocks
            PublicKey mockPublicKey = mock(PublicKey.class);
            keyUtilMock.when(() -> KeyUtil.createPublicKey(anyString())).thenReturn(mockPublicKey);
            cipherMockedStatic.when(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"))
                    .thenReturn(mockCipher);

            base64Mock.when(() -> Base64.encodeBase64String(encryptedBytes1)).thenReturn("ZW5jcnlwdGVkMQ==");
            base64Mock.when(() -> Base64.encodeBase64String(encryptedBytes2)).thenReturn("ZW5jcnlwdGVkMg==");

            // Crear instancia
            RsaCipher cipher = new RsaCipher(llavePublica, Cipher.ENCRYPT_MODE);

            // Primera llamada
            char[] input1 = "mensaje1".toCharArray();
            String result1 = cipher.encryptString(input1);

            // Segunda llamada (debería reutilizar el cipher)
            char[] input2 = "mensaje2".toCharArray();
            String result2 = cipher.encryptString(input2);

            // Verificaciones
            Assertions.assertThat(result1).isEqualTo("ZW5jcnlwdGVkMQ==");
            Assertions.assertThat(result2).isEqualTo("ZW5jcnlwdGVkMg==");

            // Verificar que init se llamó SOLO UNA VEZ (reutilización correcta)
            verify(mockCipher, times(1)).init(eq(Cipher.ENCRYPT_MODE), eq(mockPublicKey), any(OAEPParameterSpec.class));

            // Verificar que doFinal se llamó DOS VECES
            verify(mockCipher, times(2)).doFinal(any(byte[].class));

            // Verificar que getInstance se llamó solo una vez
            cipherMockedStatic.verify(() -> Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"), times(1));
        }
    }

}


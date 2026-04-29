package com.gs.ftt.cipher.algorithms.rsa.ecb;


import com.gs.ftt.cipher.common.FakeObjectFactoryTest;
import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.common.ObjetoATest;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;


import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@Slf4j
@ExtendWith(MockitoExtension.class)
public class RsaEcbCipherTest {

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


   /* @Test
    void testEncryptDecrypt() {
        RsaEcbCipherTool cipher = new RsaEcbCipherTool(llavePublica, Cipher.ENCRYPT_MODE);

        // Crear objeto con datos pequeños para no exceder el límite de RSA
        ObjetoATest prueba = new ObjetoATest();
        prueba.setCadena("Texto corto"); // Asegúrate que todos los campos sean pequeños

        // Clonar el objeto original para comparar después
        ObjetoATest original = (ObjetoATest) SerializationUtils.clone(prueba);

        // Cifrar el objeto
        cipher.encrypt(prueba);
        log.info(String.valueOf(prueba));

        // Verificar que el objeto cifrado no sea igual al original
        Assertions.assertThat(Collections.singleton(prueba)).noneSatisfy(value ->
                Assertions.assertThat(value).usingRecursiveComparison().isEqualTo(original));

        // Desencriptar el objeto
        RsaEcbCipherTool decrypt = new RsaEcbCipherTool(llavePrivada, Cipher.DECRYPT_MODE);
        decrypt.decrypt(prueba);

        // Verificar que el objeto desencriptado sea igual al original
        Assertions.assertThat(prueba).usingRecursiveComparison().isEqualTo(original);
    }*/


    @Test
    void testBadCryptoMode(){
        Assertions.assertThatExceptionOfType(CryptoException.class)
                .isThrownBy(()->new RsaEcbCipherTool(llavePrivada, -1));
    }

    @Test
    void testConcurrencia(){
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);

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
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);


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

    ///
    @Test
    void testInitCipherThrowsCryptoExceptionOnNoSuchAlgorithmOrPadding() {
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class)) {
            cipherMockedStatic.when(() -> Cipher.getInstance(anyString()))
                    .thenThrow(new NoSuchAlgorithmException("Algoritmo no encontrado"));

            Assertions.assertThatThrownBy(cipher::initCipher)
                    .isInstanceOf(CryptoException.class)
                    .hasMessageContaining("Algoritmo no encontrado");
        }
    }

    @Test
    void testInitCipherThrowsCryptoExceptionOnInvalidKey() throws Exception {
        Cipher mockCipher = mock(Cipher.class);
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class)) {
            cipherMockedStatic.when(() -> Cipher.getInstance(anyString()))
                    .thenReturn(mockCipher);

            doThrow(new InvalidKeyException("Llave inválida")).when(mockCipher).init(anyInt(), any(Key.class));

            Assertions.assertThatThrownBy(cipher::initCipher)
                    .isInstanceOf(CryptoException.class)
                    .hasMessageContaining("Llave inválida");
        }
    }

    @Test
    void testEncryptCharArrayThrowsCryptoExceptionOnIllegalBlockSize() throws Exception {
        Cipher mockCipher = mock(Cipher.class);
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class)) {
            cipherMockedStatic.when(() -> Cipher.getInstance(anyString()))
                    .thenReturn(mockCipher);

            doNothing().when(mockCipher).init(anyInt(), any(Key.class));

            doThrow(new IllegalBlockSizeException("Bloque ilegal")).when(mockCipher)
                    .doFinal(any(byte[].class));

            char[] input = "texto".toCharArray();

            Assertions.assertThatThrownBy(() -> cipher.encryptString(input))
                    .isInstanceOf(CryptoException.class)
                    .hasMessageContaining("Bloque ilegal");

            // Verifica que el arreglo haya sido limpiado
            for (char c : input) {
                Assertions.assertThat(c).isEqualTo('\0');
            }
        }
    }

    @Test
    void testEncryptCharArrayThrowsCryptoExceptionOnBadPadding() throws Exception {
        Cipher mockCipher = mock(Cipher.class);
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);

        try (MockedStatic<Cipher> cipherMockedStatic = mockStatic(Cipher.class)) {
            cipherMockedStatic.when(() -> Cipher.getInstance(anyString()))
                    .thenReturn(mockCipher);

            doNothing().when(mockCipher).init(anyInt(), any(Key.class));

            doThrow(new BadPaddingException("Padding incorrecto")).when(mockCipher)
                    .doFinal(any(byte[].class));

            char[] input = "texto".toCharArray();

            Assertions.assertThatThrownBy(() -> cipher.encryptString(input))
                    .isInstanceOf(CryptoException.class)
                    .hasMessageContaining("Padding incorrecto");

            // Verifica que el arreglo haya sido limpiado
            for (char c : input) {
                Assertions.assertThat(c).isEqualTo('\0');
            }
        }
    }


    //


    @Test
    void testCleanUpRemovesThreadLocal() throws Exception {
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);

        // Inicializar para asegurar que cipherStore tenga valor
        cipher.initCipher();

        cipher.cleanUp();

        // Usamos reflexión para acceder al campo privado cipherStore
        Field field = RsaEcbCipher.class.getDeclaredField("cipherStore");
        field.setAccessible(true);
        ThreadLocal<?> cipherStore = (ThreadLocal<?>) field.get(cipher);

        // Después de remover, el get() debe ser null
        Assertions.assertThat(cipherStore.get()).isNull();
    }

    @Test
    void testApply_ValidFieldAndDto_ShouldEncryptField() throws Exception {
        // Arrange
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = FakeObjectFactoryTest.getObject();
        String valorOriginal = objeto.getCadena();

        Field field = ObjetoATest.class.getDeclaredField("cadena");
        field.setAccessible(true);

        // Act
        cipher.apply(field, objeto);

        // Assert
        String valorCifrado = (String) field.get(objeto);
        Assertions.assertThat(valorCifrado).isNotNull();
        Assertions.assertThat(valorCifrado).isNotEqualTo(valorOriginal);
        Assertions.assertThat(valorCifrado).isNotEmpty();
    }

    @Test
    void testApply_NullFieldValue_ShouldThrowException() throws Exception {
        // Arrange
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = new ObjetoATest();
        objeto.setCadena(null);

        Field field = ObjetoATest.class.getDeclaredField("cadena");
        field.setAccessible(true);

        // Act & Assert
        Assertions.assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> cipher.apply(field, objeto));
    }

    @Test
    void testApply_EmptyFieldValue_ShouldEncryptEmptyString() throws Exception {
        // Arrange
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = new ObjetoATest();
        objeto.setCadena("");

        Field field = ObjetoATest.class.getDeclaredField("cadena");
        field.setAccessible(true);

        // Act
        cipher.apply(field, objeto);

        // Assert
        String valorCifrado = (String) field.get(objeto);
        Assertions.assertThat(valorCifrado).isNotNull();
        Assertions.assertThat(valorCifrado).isNotEmpty(); // RSA cifra incluso strings vacíos
    }

    @Test
    void testApply_MultipleCallsOnSameField_ShouldProduceDifferentResults() throws Exception {
        // Arrange
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto1 = new ObjetoATest();
        ObjetoATest objeto2 = new ObjetoATest();
        String valorOriginal = "Texto de prueba";
        objeto1.setCadena(valorOriginal);
        objeto2.setCadena(valorOriginal);

        Field field = ObjetoATest.class.getDeclaredField("cadena");
        field.setAccessible(true);

        // Act
        cipher.apply(field, objeto1);
        cipher.apply(field, objeto2);

        // Assert
        String valorCifrado1 = (String) field.get(objeto1);
        String valorCifrado2 = (String) field.get(objeto2);

        Assertions.assertThat(valorCifrado1).isNotEqualTo(valorOriginal);
        Assertions.assertThat(valorCifrado2).isNotEqualTo(valorOriginal);
        // Con RSA-OAEP, los valores cifrados son DIFERENTES cada vez (no determinístico)
        Assertions.assertThat(valorCifrado1).isNotEqualTo(valorCifrado2);
    }

    @Test
    void testApply_WithMockedFieldAccessUtil_ShouldCallUtilMethods() throws Exception {
        // Arrange
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = new ObjetoATest();
        Field field = mock(Field.class);
        String valorOriginal = "texto";

        try (MockedStatic<FieldAccessUtil> mockedUtil = mockStatic(FieldAccessUtil.class)) {
            mockedUtil.when(() -> FieldAccessUtil.getFieldValue(field, objeto))
                    .thenReturn(valorOriginal);
            mockedUtil.when(() -> FieldAccessUtil.setField(eq(field), eq(objeto), anyString()))
                    .thenAnswer(invocation -> null);

            // Act
            cipher.apply(field, objeto);

            // Assert
            mockedUtil.verify(() -> FieldAccessUtil.getFieldValue(field, objeto));
            mockedUtil.verify(() -> FieldAccessUtil.setField(eq(field), eq(objeto), anyString()));
        }
    }

    @Test
    void testApply_LongText_ShouldThrowCryptoException() throws Exception {
        // Arrange
        RsaEcbCipher cipher = new RsaEcbCipher(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = new ObjetoATest();
        // Crear un texto muy largo que exceda el límite de RSA (normalmente ~245 bytes para 2048-bit key)
        String textoLargo = "A".repeat(300);
        objeto.setCadena(textoLargo);

        Field field = ObjetoATest.class.getDeclaredField("cadena");
        field.setAccessible(true);

        // Act & Assert
        Assertions.assertThatExceptionOfType(CryptoException.class)
                .isThrownBy(() -> cipher.apply(field, objeto))
                .withMessageContaining("Data must not be longer than");
    }


}

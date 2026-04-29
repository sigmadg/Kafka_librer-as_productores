package com.gs.ftt.cipher.algorithms.ecies;

import com.gs.ftt.cipher.common.FieldAccessUtil;
import com.gs.ftt.cipher.exception.CryptoException;
import org.apache.commons.codec.binary.Base64;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.Cipher;
import java.lang.reflect.Field;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EciesCipherTest {

    private EciesCipher encryptCipher;
    private EciesCipher decryptCipher;
    private String publicKeyString;
    private String privateKeyString;
    private MockedStatic<KeyUtil> keyUtilMock;

    @BeforeEach
    void setUp() throws Exception {
        // Generar par de llaves para testing
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
        keyGen.initialize(256);
        KeyPair keyPair = keyGen.generateKeyPair();
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();

        publicKeyString = Base64.encodeBase64String(publicKey.getEncoded());
        privateKeyString = Base64.encodeBase64String(privateKey.getEncoded());

        // Mock KeyUtil
        keyUtilMock = mockStatic(KeyUtil.class);
        keyUtilMock.when(() -> KeyUtil.createPublicKey(anyString())).thenReturn(publicKey);
        keyUtilMock.when(() -> KeyUtil.createPrivateKey(anyString())).thenReturn(privateKey);
    }

    @AfterEach
    void tearDown() {
        if (keyUtilMock != null) {
            keyUtilMock.close();
        }
        if (encryptCipher != null) {
            encryptCipher.cleanUp();
        }
        if (decryptCipher != null) {
            decryptCipher.cleanUp();
        }
    }

    @Test
    void testConstructor_EncryptMode() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        assertNotNull(encryptCipher);
        keyUtilMock.verify(() -> KeyUtil.createPublicKey(publicKeyString), times(1));
    }

    @Test
    void testConstructor_DecryptMode() {
        decryptCipher = new EciesCipher(privateKeyString, Cipher.DECRYPT_MODE);
        assertNotNull(decryptCipher);
        keyUtilMock.verify(() -> KeyUtil.createPrivateKey(privateKeyString), times(1));
    }

    @Test
    void testConstructor_InvalidMode() {
        CryptoException exception = assertThrows(CryptoException.class, () -> {
            new EciesCipher(publicKeyString, 999);
        });
        assertEquals("modo de cifrado inválido", exception.getMessage());
    }

    @Test
    void testCleanUp() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        encryptCipher.cleanUp();
        // Verificar que no lanza excepción
        assertDoesNotThrow(() -> encryptCipher.cleanUp());
    }

    @Test
    void testApplyWithField() throws Exception {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);

        // Crear objeto de prueba
        TestDto dto = new TestDto();
        dto.setTestField("testValue");

        Field field = TestDto.class.getDeclaredField("testField");

        // Mock FieldAccessUtil
        try (MockedStatic<FieldAccessUtil> fieldAccessMock = mockStatic(FieldAccessUtil.class)) {
            fieldAccessMock.when(() -> FieldAccessUtil.getFieldValue(field, dto))
                    .thenReturn("testValue");

            encryptCipher.apply(field, dto);

            fieldAccessMock.verify(() -> FieldAccessUtil.getFieldValue(field, dto), times(1));
            fieldAccessMock.verify(() -> FieldAccessUtil.setField(eq(field), eq(dto), anyString()), times(1));
        }
    }

    @Test
    void testApplyWithString() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        String result = encryptCipher.apply("testValue");

        assertNotNull(result);
        assertNotEquals("testValue", result);
        assertTrue(result.length() > 0);
    }

    @Test
    void testEncryptString() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        char[] input = "testValue".toCharArray();

        String encrypted = encryptCipher.encryptString(input);

        assertNotNull(encrypted);
        assertNotEquals("testValue", encrypted);
        // Verificar que el char array fue limpiado
        for (char c : input) {
            assertEquals('\0', c);
        }
    }

    @Test
    void testEncryptString_EmptyString() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        char[] input = "".toCharArray();

        assertDoesNotThrow(() -> {
            String result = encryptCipher.encryptString(input);
            assertNotNull(result);
        });
    }

    @Test
    void testEncryptString_NullCharArray() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);

        assertThrows(NullPointerException.class, () -> {
            encryptCipher.encryptString(null);
        });
    }

    @Test
    void testInitCipher_MultipleThreads() throws InterruptedException {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);

        Thread thread1 = new Thread(() -> {
            encryptCipher.encryptString("thread1".toCharArray());
        });

        Thread thread2 = new Thread(() -> {
            encryptCipher.encryptString("thread2".toCharArray());
        });

        thread1.start();
        thread2.start();
        thread1.join();
        thread2.join();

        // Verificar que no hay excepciones
        assertDoesNotThrow(() -> encryptCipher.cleanUp());
    }

    @Test
    void testEncryptDecryptRoundTrip() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        decryptCipher = new EciesCipher(privateKeyString, Cipher.DECRYPT_MODE);

        String original = "Hello World!";
        String encrypted = encryptCipher.apply(original);
        String decrypted = decryptCipher.apply(encrypted);

        assertEquals(original, decrypted);
    }

    @Test
    void testEncryptString_ThreadLocalReuse() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);

        // Primera llamada - inicializa cipher
        String result1 = encryptCipher.encryptString("test1".toCharArray());
        assertNotNull(result1);

        // Segunda llamada - reutiliza cipher
        String result2 = encryptCipher.encryptString("test2".toCharArray());
        assertNotNull(result2);

        // Los resultados deben ser diferentes para entradas diferentes
        assertNotEquals(result1, result2);
    }

    @Test
    void testApplyWithSpecialCharacters() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        String special = "!@#$%^&*()_+{}[]|:;<>?,./~`";

        String encrypted = encryptCipher.apply(special);
        assertNotNull(encrypted);
        assertNotEquals(special, encrypted);
    }

    @Test
    void testApplyWithUnicodeCharacters() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        String unicode = "こんにちは世界";

        String encrypted = encryptCipher.apply(unicode);
        assertNotNull(encrypted);
        assertNotEquals(unicode, encrypted);
    }

    @Test
    void testCleanUp_MultipleCallsSafe() {
        encryptCipher = new EciesCipher(publicKeyString, Cipher.ENCRYPT_MODE);
        encryptCipher.encryptString("test".toCharArray());

        encryptCipher.cleanUp();
        encryptCipher.cleanUp();
        encryptCipher.cleanUp();

        // Verificar que múltiples llamadas no causan problemas
        assertDoesNotThrow(() -> encryptCipher.cleanUp());
    }

    // Clase de prueba para testing
    private static class TestDto {
        private String testField;

        public String getTestField() {
            return testField;
        }

        public void setTestField(String testField) {
            this.testField = testField;
        }
    }
}
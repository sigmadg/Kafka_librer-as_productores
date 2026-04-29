package com.gs.ftt.cipher.algorithms.aes;

import com.gs.ftt.cipher.exception.CryptoException;
import org.apache.commons.codec.binary.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para AesObjectCipher
 */
@DisplayName("AesObjectCipher Tests")
class AesObjectCipherTest {

    private String aesKeyBase64;
    private String hmacKeyBase64;
    private AesObjectCipher encryptor;
    private AesObjectCipher decryptor;
    private MockedStatic<com.gs.ftt.cipher.common.PropertiesUtil> mockedPropertiesUtil;

    @BeforeEach
    void setUp() throws NoSuchAlgorithmException {
        // Generar claves válidas para AES-256 y HMAC-SHA256
        KeyGenerator aesKeyGen = KeyGenerator.getInstance("AES");
        aesKeyGen.init(256);
        SecretKey aesSecretKey = aesKeyGen.generateKey();
        aesKeyBase64 = Base64.encodeBase64String(aesSecretKey.getEncoded());

        KeyGenerator hmacKeyGen = KeyGenerator.getInstance("HmacSHA256");
        hmacKeyGen.init(256);
        SecretKey hmacSecretKey = hmacKeyGen.generateKey();
        hmacKeyBase64 = Base64.encodeBase64String(hmacSecretKey.getEncoded());

        // Mock PropertiesUtil
        mockedPropertiesUtil = Mockito.mockStatic(com.gs.ftt.cipher.common.PropertiesUtil.class);
        mockedPropertiesUtil.when(() -> com.gs.ftt.cipher.common.PropertiesUtil.getProperty("AES"))
                .thenReturn("AES/CBC/PKCS5Padding");

        // Inicializar encriptador y desencriptador
        encryptor = new AesObjectCipher(aesKeyBase64, hmacKeyBase64, Cipher.ENCRYPT_MODE);
        decryptor = new AesObjectCipher(aesKeyBase64, hmacKeyBase64, Cipher.DECRYPT_MODE);
    }

    @AfterEach
    void tearDown() {
        if (mockedPropertiesUtil != null) {
            mockedPropertiesUtil.close();
        }
        if (encryptor != null) {
            encryptor.cleanUp();
        }
        if (decryptor != null) {
            decryptor.cleanUp();
        }
    }

    @Test
    @DisplayName("Debe crear instancia con modo de encriptación")
    void testConstructorEncryptMode() {
        assertNotNull(encryptor);
    }

    @Test
    @DisplayName("Debe crear instancia con modo de desencriptación")
    void testConstructorDecryptMode() {
        assertNotNull(decryptor);
    }

    @Test
    @DisplayName("Debe lanzar excepción con modo inválido")
    void testConstructorInvalidMode() {
        assertThrows(CryptoException.class, () -> {
            new AesObjectCipher(aesKeyBase64, hmacKeyBase64, 999);
        });
    }

    @Test
    @DisplayName("Debe encriptar texto simple correctamente")
    void testEncryptSimpleText() {
        String plainText = "Texto de prueba";
        String encrypted = encryptor.apply(plainText);

        assertNotNull(encrypted);
        assertFalse(encrypted.isEmpty());
        assertNotEquals(plainText, encrypted);
    }

    @Test
    @DisplayName("Debe desencriptar texto correctamente")
    void testDecryptText() {
        String plainText = "Texto de prueba para desencriptar";
        String encrypted = encryptor.apply(plainText);
        String decrypted = decryptor.apply(encrypted);

        assertEquals(plainText, decrypted);
    }

    @Test
    @DisplayName("Debe encriptar y desencriptar texto vacío")
    void testEncryptDecryptEmptyString() {
        String plainText = "";
        String encrypted = encryptor.apply(plainText);
        String decrypted = decryptor.apply(encrypted);

        assertEquals(plainText, decrypted);
    }

    @Test
    @DisplayName("Debe encriptar y desencriptar texto con caracteres especiales")
    void testEncryptDecryptSpecialCharacters() {
        String plainText = "Texto con ñ, acentós, símbolos: @#$%&*()";
        String encrypted = encryptor.apply(plainText);
        String decrypted = decryptor.apply(encrypted);

        assertEquals(plainText, decrypted);
    }

    @Test
    @DisplayName("Debe encriptar y desencriptar texto largo")
    void testEncryptDecryptLongText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("Texto largo de prueba ");
        }
        String plainText = sb.toString();
        String encrypted = encryptor.apply(plainText);
        String decrypted = decryptor.apply(encrypted);

        assertEquals(plainText, decrypted);
    }

    @Test
    @DisplayName("Debe generar diferentes valores encriptados para el mismo texto")
    void testEncryptionGeneratesDifferentValues() {
        // Crear dos encriptadores diferentes (con IVs aleatorios diferentes)
        AesObjectCipher encryptor1 = new AesObjectCipher(aesKeyBase64, hmacKeyBase64, Cipher.ENCRYPT_MODE);
        AesObjectCipher encryptor2 = new AesObjectCipher(aesKeyBase64, hmacKeyBase64, Cipher.ENCRYPT_MODE);

        String plainText = "Mismo texto";
        String encrypted1 = encryptor1.apply(plainText);
        String encrypted2 = encryptor2.apply(plainText);

        assertNotEquals(encrypted1, encrypted2, "Los textos encriptados deben ser diferentes debido a IVs diferentes");

        encryptor1.cleanUp();
        encryptor2.cleanUp();
    }

    @Test
    @DisplayName("Debe lanzar excepción al desencriptar con hash inválido")
    void testDecryptInvalidHash() {
        String plainText = "Texto de prueba";
        String encrypted = encryptor.apply(plainText);

        // Modificar el texto encriptado para invalidar el hash
        byte[] encryptedBytes = Base64.decodeBase64(encrypted);
        encryptedBytes[encryptedBytes.length - 1] ^= 1; // Modificar último byte
        String tamperedEncrypted = Base64.encodeBase64String(encryptedBytes);

        assertThrows(CryptoException.class, () -> {
            decryptor.apply(tamperedEncrypted);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción al desencriptar datos muy cortos")
    void testDecryptTooShortData() {
        byte[] shortData = new byte[10]; // Menos del mínimo requerido (IV + MAC)
        String shortEncrypted = Base64.encodeBase64String(shortData);

        assertThrows(CryptoException.class, () -> {
            decryptor.apply(shortEncrypted);
        });
    }

    @Test
    @DisplayName("Debe concatenar bytes correctamente")
    void testConcatenateBytes() {
        byte[] first = {1, 2, 3};
        byte[] second = {4, 5, 6};
        byte[] result = AesObjectCipher.concatenateBytes(first, second);

        assertArrayEquals(new byte[]{1, 2, 3, 4, 5, 6}, result);
        assertEquals(6, result.length);
    }

    @Test
    @DisplayName("Debe concatenar bytes con arrays vacíos")
    void testConcatenateBytesWithEmptyArrays() {
        byte[] first = {1, 2, 3};
        byte[] empty = {};
        byte[] result = AesObjectCipher.concatenateBytes(first, empty);

        assertArrayEquals(first, result);
    }

    @Test
    @DisplayName("Debe aplicar encriptación a campo de objeto")
    void testApplyToField() throws NoSuchFieldException {
        TestObject obj = new TestObject();
        obj.setFieldValue("Valor sensible");

        Field field = TestObject.class.getDeclaredField("fieldValue");
        field.setAccessible(true);

        // Mock FieldAccessUtil si es necesario
        try (MockedStatic<com.gs.ftt.cipher.common.FieldAccessUtil> mockedFieldUtil =
                     Mockito.mockStatic(com.gs.ftt.cipher.common.FieldAccessUtil.class)) {

            mockedFieldUtil.when(() -> com.gs.ftt.cipher.common.FieldAccessUtil.getFieldValue(field, obj))
                    .thenReturn("Valor sensible");

            mockedFieldUtil.when(() -> com.gs.ftt.cipher.common.FieldAccessUtil.setField(
                            eq(field), eq(obj), anyString()))
                    .thenAnswer(invocation -> {
                        obj.setFieldValue(invocation.getArgument(2));
                        return null;
                    });

            encryptor.apply(field, obj);

            assertNotEquals("Valor sensible", obj.getFieldValue());
            assertNotNull(obj.getFieldValue());
        }
    }

    @Test
    @DisplayName("Debe limpiar ThreadLocal correctamente")
    void testCleanUp() {
        String plainText = "Texto de prueba";
        encryptor.apply(plainText); // Esto inicializa el ThreadLocal

        assertDoesNotThrow(() -> encryptor.cleanUp());
    }

    @Test
    @DisplayName("Debe manejar múltiples encriptaciones con mismo encriptador")
    void testMultipleEncryptions() {
        String text1 = "Primera encriptación";
        String text2 = "Segunda encriptación";
        String text3 = "Tercera encriptación";

        String enc1 = encryptor.apply(text1);
        String enc2 = encryptor.apply(text2);
        String enc3 = encryptor.apply(text3);

        String dec1 = decryptor.apply(enc1);
        String dec2 = decryptor.apply(enc2);
        String dec3 = decryptor.apply(enc3);

        assertEquals(text1, dec1);
        assertEquals(text2, dec2);
        assertEquals(text3, dec3);
    }

    @Test
    @DisplayName("Debe verificar tamaño del IV")
    void testInitializationVectorSize() {
        assertEquals(16, AesObjectCipher.INITIALIZATION_VECTOR_SIZE);
    }

    @Test
    @DisplayName("Debe verificar constantes definidas")
    void testConstants() {
        assertEquals(0, AesObjectCipher.INDEX_0);
        assertEquals("AES", AesObjectCipher.AES_KEYSPEC);
        assertEquals("HmacSHA256", AesObjectCipher.H_MAC_SHA_256);
        assertEquals("AES/CBC/PKCS5Padding", AesObjectCipher.AES_CBC_PKCS5_PADDING);
    }

    @Test
    @DisplayName("Debe manejar claves AES de diferentes tamaños válidos")
    void testDifferentAesKeySizes() throws NoSuchAlgorithmException {
        // AES acepta claves de 128, 192 y 256 bits
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");

        // Probar con AES-128
        keyGen.init(128);
        String key128 = Base64.encodeBase64String(keyGen.generateKey().getEncoded());
        assertDoesNotThrow(() -> {
            AesObjectCipher cipher = new AesObjectCipher(key128, hmacKeyBase64, Cipher.ENCRYPT_MODE);
            cipher.cleanUp();
        });

        // Probar con AES-192 (si está disponible)
        try {
            keyGen.init(192);
            String key192 = Base64.encodeBase64String(keyGen.generateKey().getEncoded());
            assertDoesNotThrow(() -> {
                AesObjectCipher cipher = new AesObjectCipher(key192, hmacKeyBase64, Cipher.ENCRYPT_MODE);
                cipher.cleanUp();
            });
        } catch (Exception e) {
            // AES-192 puede no estar disponible en algunas JVMs
        }
    }

    @Test
    @DisplayName("Debe lanzar excepción con Base64 inválido en clave AES")
    void testInvalidBase64AesKey() {
        // String que no es Base64 válido
        String invalidKey = "esto@no#es$base64!válido";

        assertThrows(Exception.class, () -> {
            new AesObjectCipher(invalidKey, hmacKeyBase64, Cipher.ENCRYPT_MODE);
        });
    }


    // Clase auxiliar para pruebas
    static class TestObject {
        private String fieldValue;

        public String getFieldValue() {
            return fieldValue;
        }

        public void setFieldValue(String fieldValue) {
            this.fieldValue = fieldValue;
        }
    }
}
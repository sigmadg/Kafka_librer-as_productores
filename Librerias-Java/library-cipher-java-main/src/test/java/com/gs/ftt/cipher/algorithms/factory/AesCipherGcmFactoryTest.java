package com.gs.ftt.cipher.algorithms.factory;

import com.gs.ftt.cipher.algorithms.aes.gcm.AesGcmObjectCipher;
import com.gs.ftt.cipher.factory.AesCipherGcmFactory;
import com.gs.ftt.cipher.model.Access;
import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;

import static org.assertj.core.api.Assertions.assertThat;

public class AesCipherGcmFactoryTest {

    @Test
    void testCreateCipher_ReturnsAesGcmObjectCipher_EncryptMode() {
        // Preparar Access con datos válidos
        Access access = new Access();
        access.setSymmetricCode("clave-simetrica-valida-1234567890");
        access.setAuthenticationHashCode("auth-hash-valido-0987654321");

        AesCipherGcmFactory factory = new AesCipherGcmFactory();

        // Ejecutar método con ENCRYPT_MODE
        AesGcmObjectCipher cipher = (AesGcmObjectCipher) factory.createCipher(Cipher.ENCRYPT_MODE, access);

        // Validaciones
        assertThat(cipher).isNotNull();
        assertThat(cipher).isInstanceOf(AesGcmObjectCipher.class);
    }

    @Test
    void testCreateCipher_ReturnsAesGcmObjectCipher_DecryptMode() {
        // Preparar Access con datos válidos
        Access access = new Access();
        access.setSymmetricCode("otra-clave-simetrica-abcdef123456");
        access.setAuthenticationHashCode("otro-auth-hash-654321fedcba");

        AesCipherGcmFactory factory = new AesCipherGcmFactory();

        // Ejecutar método con DECRYPT_MODE
        AesGcmObjectCipher cipher = (AesGcmObjectCipher) factory.createCipher(Cipher.DECRYPT_MODE, access);

        // Validaciones
        assertThat(cipher).isNotNull();
        assertThat(cipher).isInstanceOf(AesGcmObjectCipher.class);
    }
}

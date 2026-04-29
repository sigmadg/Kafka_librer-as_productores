package com.gs.ftt.cipher.algorithms.factory;

import com.gs.ftt.cipher.factory.RsaEcbCipherFactory;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.cipher.algorithms.rsa.RsaCipher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.Cipher;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)

public class RsaEcbCipherFactoryTest {

    @Test
    void testCreateCipher_DecryptMode_ReturnsCipher() throws Exception {
        // Generar par de llaves RSA válidas
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        keyPairGen.initialize(2048);
        KeyPair keyPair = keyPairGen.generateKeyPair();

        String privateKeyBase64 = Base64.getEncoder().encodeToString(
                ((RSAPrivateKey) keyPair.getPrivate()).getEncoded()
        );

        Access access = new Access();
        access.setPrivateAccess(privateKeyBase64);

        RsaEcbCipherFactory factory = new RsaEcbCipherFactory();
        RsaCipher cipher = (RsaCipher) factory.createCipher(Cipher.DECRYPT_MODE, access);

        assertThat(cipher).isNotNull();
    }

    @Test
    void testCreateCipher_EncryptMode_ReturnsCipher() throws Exception {
        // Generar par de llaves RSA válidas
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        keyPairGen.initialize(2048);
        KeyPair keyPair = keyPairGen.generateKeyPair();

        String publicKeyBase64 = Base64.getEncoder().encodeToString(
                ((RSAPublicKey) keyPair.getPublic()).getEncoded()
        );

        Access access = new Access();
        access.setPublicAccess(publicKeyBase64);

        RsaEcbCipherFactory factory = new RsaEcbCipherFactory();
        RsaCipher cipher = (RsaCipher) factory.createCipher(Cipher.ENCRYPT_MODE, access);

        assertThat(cipher).isNotNull();
    }
}

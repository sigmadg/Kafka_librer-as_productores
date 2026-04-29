package com.gs.ftt.cipher.algorithms.factory;

import com.gs.ftt.cipher.algorithms.fernet.FernetObjectCipher;
import com.gs.ftt.cipher.factory.FernetCipherFactory;
import com.gs.ftt.cipher.model.Access;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import java.security.SecureRandom;
import java.util.Base64;

public class FernetCipherFactoryTest {

    @Test
    void testCreateCipher_ReturnsFernetObjectCipher() {
        // Clave Fernet válida: 32 bytes en Base64 URL-safe
        byte[] keyBytes = new byte[32];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i; // valor determinista, no random
        }
        String fernetKey = Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes);

        // Preparar Access
        Access access = new Access();
        access.setSymmetricCodeFernet(fernetKey);
        access.setTimeToLive(3600L);

        FernetCipherFactory factory = new FernetCipherFactory();

        // Ejecutar el método
        FernetObjectCipher cipher = (FernetObjectCipher) factory.createCipher(1, access);

        // Validación
        assertThat(cipher).isNotNull();
        assertThat(cipher).isInstanceOf(FernetObjectCipher.class);
    }
}

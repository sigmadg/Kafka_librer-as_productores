package com.gs.ftt.cipher.algorithms.fernet;

import com.gs.ftt.cipher.common.ObjectFernetTest;
import com.gs.ftt.cipher.common.PropertiesUtil;
import com.gs.ftt.cipher.constant.CryptoConstants;
import com.gs.ftt.cipher.exception.CryptoException;
import com.macasaet.fernet.Key;
import lombok.extern.slf4j.Slf4j;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;

import javax.crypto.Cipher;
import java.util.Collections;

@Slf4j
@SpringBootTest(classes = {PropertiesUtil.class})
public class FernetObjectCipherTest {

  Key key = Key.generateKey();

  @Test
  void EncryptDecryptTest() {
    FernetCipherTool fernetObjectCipher = new FernetCipherTool(key.serialise(), Cipher.ENCRYPT_MODE, CryptoConstants.THREE_MINUTES);
    ObjectFernetTest prueba = new ObjectFernetTest("test");
    // Crear una copia manual del valor original
    String originalValue = prueba.getCadena();
    
    fernetObjectCipher.encrypt(prueba);

    log.info("ENCRYPT {}", prueba);

    // Verificar que el valor se ha cifrado (es diferente al original)
    Assertions.assertThat(prueba.getCadena()).isNotEqualTo(originalValue);

    FernetCipherTool decrypt = new FernetCipherTool(key.serialise(), Cipher.DECRYPT_MODE, CryptoConstants.THREE_MINUTES);
    decrypt.decrypt(prueba);

    // Verificar que después del descifrado, el valor es igual al original
    Assertions.assertThat(prueba.getCadena()).isEqualTo(originalValue);
  }

  @Test
  void testBadCryptoMode() {
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(() -> new FernetCipherTool(key.serialise(), -1, CryptoConstants.THREE_MINUTES));
  }
}
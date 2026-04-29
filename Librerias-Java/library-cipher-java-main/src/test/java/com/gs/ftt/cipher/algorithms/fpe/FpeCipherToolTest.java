package com.gs.ftt.cipher.algorithms.fpe;

import com.gs.ftt.cipher.common.ObjetoBTest;
import com.gs.ftt.cipher.exception.CryptoException;
import com.privacylogistics.FF3Cipher;
import lombok.extern.slf4j.Slf4j;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import java.lang.reflect.Field;


@Slf4j
@ExtendWith(MockitoExtension.class)
public class FpeCipherToolTest {

  private String key = "2DE79D2320F5585D68CE47882AE256D6";
  private String tweak = "CBD09280979564";
  private String alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_ ";




  @Test
  void testBadCryptoMode(){
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()->new FpeCipherTool(key, tweak, alphabet, -1));
  }

  @Test
  void testBadPadding() throws NoSuchFieldException, IllegalAccessException, IllegalBlockSizeException, BadPaddingException {
    FpeObjectCipher cipher = new FpeObjectCipher(key, tweak, alphabet, Cipher.ENCRYPT_MODE);

    FF3Cipher mockCipher = Mockito.mock(FF3Cipher.class);

    Mockito.when(mockCipher.decrypt(ArgumentMatchers.anyString())).thenThrow(BadPaddingException.class);
    Mockito.when(mockCipher.encrypt(ArgumentMatchers.anyString())).thenThrow(BadPaddingException.class);

    Field field = FpeObjectCipher.class.getDeclaredField("cipher");
    field.setAccessible(true);
    field.set(cipher, mockCipher);

    Assertions.assertThatExceptionOfType(CryptoException.class ).isThrownBy(
        ()->cipher.encryptString("prueba")
    );

    Assertions.assertThatExceptionOfType(CryptoException.class ).isThrownBy(
        ()->cipher.decryptString("prueba")
    );

  }

  @Test
  void testEncryptField() throws NoSuchFieldException {
    ObjetoBTest objetob = new ObjetoBTest("atributo");
    FpeObjectCipher cipher = new FpeObjectCipher(key, tweak, alphabet, Cipher.ENCRYPT_MODE);
    Field atributo = ObjetoBTest.class.getDeclaredField("atributo");

    Assertions.assertThatNoException().isThrownBy(
        ()->cipher.apply(atributo, objetob)
    );


  }

}

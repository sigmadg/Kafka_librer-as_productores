package com.gs.ftt.cipher.algorithms.ecies;

import com.gs.ftt.cipher.algorithms.rsa.KeyUtil;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class KeyUtilTest {
  private String fakeKey = "aaaaaaa";
  @Test
  void testBadKey(){
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()-> com.gs.ftt.cipher.algorithms.ecies.KeyUtil.createPrivateKey(fakeKey) );

    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()-> com.gs.ftt.cipher.algorithms.ecies.KeyUtil.createPublicKey(fakeKey) );
  }

}

package com.gs.ftt.cipher.algorithms.rsa;

import com.gs.ftt.cipher.common.PropertiesUtil;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@ExtendWith(MockitoExtension.class)

public class KeyUtilTest {
  private String fakeKey = "aaaaaaa";
  @Test
  void testBadKey(){
    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()-> KeyUtil.createPrivateKey(fakeKey) );

    Assertions.assertThatExceptionOfType(CryptoException.class)
        .isThrownBy(()-> KeyUtil.createPublicKey(fakeKey) );
  }

}

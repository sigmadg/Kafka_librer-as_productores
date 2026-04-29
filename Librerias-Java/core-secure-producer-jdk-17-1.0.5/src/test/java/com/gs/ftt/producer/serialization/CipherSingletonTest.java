package com.gs.ftt.producer.serialization;

import com.gs.ftt.cipher.algorithms.aes.AesCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CipherSingletonTest {

  AesCipherTool aesCipherTool;
  Access access;

  @BeforeEach
  public void setUp() {
    this.aesCipherTool = Mockito.mock(AesCipherTool.class);
    this.access = new Access();
  }

  @Test
  public void testCipherSingleton() {
    CipherSingleton.setInstance(KafkaConstants.AES, this.aesCipherTool);
    CipherSingleton.setCurrentCipherId(this.access.getAccessId());

    Assertions.assertThat(CipherSingleton.getInstance(KafkaConstants.AES)).usingRecursiveAssertion()
            .isEqualTo(this.aesCipherTool);
    Assertions.assertThat(CipherSingleton.getCurrentCipherId())
            .isEqualTo(this.access.getAccessId());

  }

  @Test
  public void getIntanceTest() {
    CipherSingleton.setInstance(KafkaConstants.AES, this.aesCipherTool);
    CipherSingleton.setCurrentCipherId(this.access.getAccessId());
    CipherSingleton.getInstance(KafkaConstants.AES);

  }

  @Test
  public void getIntanceExepcion() {
    try {
      CipherSingleton.getInstance("RSA");

    }
    catch (RuntimeException e) {
      Assertions.assertThat(e).isInstanceOf(SecureProducerConfigException.class);
    }
  }

  @Test
  void getIntanceExepcionAndCause() {
    String message = "Test exception message";
    Throwable cause = new Throwable("Test cause");

    SecureProducerConfigException exception = new SecureProducerConfigException(message, cause);

    Assertions.assertThat(exception).isNotNull();
    Assertions.assertThat(exception.getMessage()).isEqualTo(message);
    Assertions.assertThat(exception.getCause()).isEqualTo(cause);
  }

  @Test
  void testWhenInstanceNotFound() {
    String algorithm = "NON_EXISTENT_ALGORITHM";

    Assertions.assertThatThrownBy(() -> CipherSingleton.getInstance(algorithm))
        .isInstanceOf(SecureProducerConfigException.class);
  }

}

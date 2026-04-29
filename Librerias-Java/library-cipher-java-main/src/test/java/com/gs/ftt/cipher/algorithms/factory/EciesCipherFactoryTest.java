package com.gs.ftt.cipher.algorithms.factory;

import com.gs.ftt.cipher.factory.EciesCipherFactory;
import com.gs.ftt.cipher.model.Access;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.Cipher;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class EciesCipherFactoryTest {

  private String llavePublica = "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAErA4DrAAkdGxGCYr0FdLU2FHPhYuQldJcpDUPkXHADxx9ziE0" +
      "OfF0cbuuXU3f4vWMcpGL3M1Ey1o5CeWBs1aQoQ=";

  private String llavePrivada = "MEECAQAwEwYHKoZIzj0CAQYIKoZIzj0DAQcEJzAlAgEBBCCYuMqC2jSHNELWRDz3ns70Xn0mc8c3nupj" +
      "hd/jviCDpw=";

  @Test
  void testFactoryDecipher(){
    Access keys = new Access();
    keys.setPrivateAccess(llavePrivada);
    EciesCipherFactory factory = new EciesCipherFactory();
    Assertions.assertThatNoException().isThrownBy(
        ()->{
          factory.createCipher(Cipher.DECRYPT_MODE, keys);
        }
    );

  }

  @Test
  void testFactoryCipher(){
    Access keys = new Access();
    keys.setPublicAccess(llavePublica);
    EciesCipherFactory factory = new EciesCipherFactory();
    Assertions.assertThatNoException().isThrownBy(
        ()->{
          factory.createCipher(Cipher.ENCRYPT_MODE, keys);
        }
    );

  }

}

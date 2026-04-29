package com.gs.ftt.cipher.algorithms;

import com.gs.ftt.cipher.CipherTool;
import com.gs.ftt.cipher.common.FakeObjectFactoryTest;
import com.gs.ftt.cipher.common.ObjectETest;
import com.gs.ftt.cipher.common.ObjectFTest;
import com.gs.ftt.cipher.common.ObjetoATest;
import com.gs.ftt.cipher.common.PropertiesUtil;
import com.gs.ftt.cipher.model.Access;
import lombok.extern.slf4j.Slf4j;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import javax.crypto.Cipher;
import java.util.Collections;

@Slf4j
@ExtendWith(MockitoExtension.class)
@SpringBootTest(classes = {PropertiesUtil.class})
public class MultiCipherTest {

  private String llaveSimetrica = "eaaWjmky3OVAPkCSoaNrFdRbTmqhReFpa9dfUsGdztk";
  private String hash = "zy7zb5mKgLNdGVQXIeEVhU1YlZwBQ+NiDrPvlYDJnrM=";
  private String llavePublica = "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAErA4DrAAkdGxGCYr0FdLU2FHPhYuQldJcpDUPkXHADxx9zi" +
      "E0OfF0cbuuXU3f4vWMcpGL3M1Ey1o5CeWBs1aQoQ=";
  private String llavePrivada = "MEECAQAwEwYHKoZIzj0CAQYIKoZIzj0DAQcEJzAlAgEBBCCYuMqC2jSHNELWRDz3ns70Xn0mc8c3nupj" +
      "hd/jviCDpw=";

  private String publicaRsa = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2LP2v58uVw7iH/bYFSZnl8HOy3VBM1u" +
      "+/GFOuwBnMT" +
      "KoZ/B3s8RQPDB+YTVM9TpIuMe9QasmrcaVp3DLa2ekVsTKSqPvMrLsvsorY8dESX1IqinSWjX7NCLZjf+pDK2FV81UfFdalInwh" +
      "8RJUkh+ekScdfmz3noLyvK8gHPCTlVvdf6drWDZzTYttjy2wsN2shIpgZ6PTWy4s1213SRJPvXa98MV3O3XYEqHAlCL6kUo0uSL" +
      "iLr0TUqcByRbC/z8N8CdrRmX5YBk/C3ll1oJG9c5xGw36y6IfXz3IGaUwxiOct/5QXUxWdNqieRjmOZ9OH1V169qpVFudnpAUYYGZQIDAQAB";

  private String privadaRsa = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQDYs/a" +
      "/ny5XDuIf9tgVJmeXwc7LdUEzW778YU67AGcxMqhn8HezxFA8MH5hNUz1Oki4x71BqyatxpWncMtrZ6RWxMpKo+8ysuy+yitjx0RJfUiqKd" +
      "JaNfs0ItmN/6kMrYVXzVR8V1qUifCHxElSSH56RJx1+bPeegvK8ryAc8JOVW91/p2tYNnNNi22PLbCw3ayEimBno9NbLizXbXdJEk+9dr" +
      "3wxXc7ddgSocCUIvqRSjS5IuIuvRNSpwHJFsL/Pw3wJ2tGZflgGT8LeWXWgkb1znEbDfrLoh9fPcgZpTDGI5y3/lBdTFZ02qJ5GOY5n0" +
      "4fVXXr2qlUW52ekBRhgZlAgMBAAECggEAFbNBzpMPZibmpHpIzadkoMkG3w9tGcpCcA4DfwztiHrw68WkCwOp4Dkf8raOcBEn1p8j19" +
      "defnDgLB4KtMTya0D2G+7aJWrO89UVbr612yEZXXbmKmP09ZXW0NYs9MjMjUwRvYjW2ICOrl3M1NlPFwnXXCYG6cyxcR+JGljdOJA89" +
      "A6cyg4JeJ6YtnGV1EgoGVleWBk5ILumY1F9x6kQ8MUY2+eyroNwvSk6Puk90JmUk3YS8aqE6VAzUicOlb93a8xdBO6uASTFgMj0MbP7Id" +
      "HObjMtN+ie51hWlDBN5upSWh3WQcXNtDFAKB8RqjtsvG/UuM/ScH6VJUC8bI7eGQKBgQDwj3qPdQc9h8IbOfsCW24Y8Hzs0nbreH3tah4YH" +
      "pd1xNf/Wu22vcUcskKcnhsnmdLAqvn6y2mKjA+5KxgRL77UTMHa+6WXSgdcsPuk1qtuxKI1B2Y+ja/Q+nleZnYbXWHTSdaAD74EL3Fxy6C" +
      "FjViLepLLxRQCE6NfvR+6PjatWQKBgQDmnH7anZ8mp+0y3seC2V+/PK8QBXKfxFLzxxfX+jgJxdlpyX7Wrs+p/XtakDrJIIAXgVObpIUk" +
      "/Xu7VySDU6d2Fug4ktzyOuDMPRi5FhpR/Q/ahYy7BG0pKbwWi7MrZuUSbHb70W58YZwv8dCvWbuavWWOBEUX6FhcdDdrWmuD7QKBgAlYa" +
      "Zh9IWTgi0fnfrretm49mXzRyFDpg2rfvn+NYLDwjrua2rVItgmhWzkeY0usjCVz/vYhRN5fBpVY+TxhsHYq7TUGpa408AhHz97dgBdziC" +
      "GrQeuYMYZa1LA4Jsp1XEGLEswy0Fz1QuD62ieWECSLBHzqERbrkGM9w6fGlvUxAoGBAJHjpwy+cpSN360y6pyIz923kjhceetA1AmMhjU" +
      "IArOMCsK1yhwecxljVsowPEBI4z/7fN0V83U3NzOJKXw7S9GVJEvF/Sjwvo32iNFufjAoHANuQV1+q2BDGs5YinyGl5xUKeGc2Hyvc5OR" +
      "Myf7aIe4EasKYHuDbYLvsq+jgCjxAoGAd53SeIz/KdEEyNjgVLeZTzDG2dfCcjeQvpGZWPPA22CFY/qoSJeOy+xW3/Eq7ZoED7HCcglfCW" +
      "SGAqrqxG/Nj/4oLudyhey9b6MktwAVIEvqmCatHMxMM+3dGRJs2b/TLmUxRKGmPW0aTdp3LVRk2aMEBKRLmQ4L4Fzs3wRwNYY=";

  @Test
  void testMultiEncryptAesEcies(){

    ObjectETest objectE = new ObjectETest();
    objectE.setAtributoAes("CIFRA AES");
    objectE.setAtributoEcies("CIFRA ECIES");

    Access keys = new Access();
    keys.setPrivateAccess(llavePrivada);
    keys.setPublicAccess(llavePublica);
    keys.setSymmetricCode(llaveSimetrica);
    keys.setAuthenticationHashCode(hash);

    CipherTool cipherTool = new CipherTool(keys, Cipher.ENCRYPT_MODE);

    cipherTool.encrypt(objectE);

  }

 /* @Test
  void testMultiEncrypt() {
    // Crear objeto con atributos cifrables
    ObjectETest objectE = new ObjectETest();
    objectE.setAtributoAes("CIFRA AES");
    objectE.setAtributoEcies("CIFRA ECIES");

    // Configurar llaves de acceso
    Access keys = new Access();
    keys.setAccessId("ID ACCESO");
    keys.setPrivateAccess(privadaRsa);
    keys.setPublicAccess(publicaRsa);
    keys.setSymmetricCode(llaveSimetrica);
    keys.setAuthenticationHashCode(hash);

    // Crear herramienta de cifrado
    CipherTool cipherTool = new CipherTool(keys, Cipher.ENCRYPT_MODE);

    // Crear objeto de prueba
    ObjetoATest prueba = FakeObjectFactoryTest.getObject();
    prueba.setCadena("Texto corto"); // Asegúrate que no exceda el límite de RSA

    // Clonar el original para comparación
    ObjetoATest original = (ObjetoATest) SerializationUtils.clone(prueba);

    // Cifrar
    cipherTool.encrypt(prueba);
    log.info("Objeto cifrado: {}", prueba);

    // Verificar que el objeto cifrado no sea igual al original
    Assertions.assertThat(prueba)
            .usingRecursiveComparison()
            .isNotEqualTo(original);

    // Descifrar
    CipherTool decrypt = new CipherTool(keys, Cipher.DECRYPT_MODE);
    decrypt.decrypt(prueba);

    // Verificar que el objeto descifrado sea igual al original
    Assertions.assertThat(prueba)
            .usingRecursiveComparison()
            .isEqualTo(original);
  }*/


  @Test
  void testMultiEncryptAesRsa(){

    ObjectFTest objectF = new ObjectFTest();
    objectF.setAtributoAes("CIFRA AES");
    objectF.setAtributoRsa("CIFRA RSA");

    Access keys = new Access();
    keys.setPrivateAccess(privadaRsa);
    keys.setPublicAccess(publicaRsa);
    keys.setSymmetricCode(llaveSimetrica);
    keys.setAuthenticationHashCode(hash);

    CipherTool cipherTool = new CipherTool(keys, Cipher.ENCRYPT_MODE);

    cipherTool.encrypt(objectF);

  }

  @Test
  void testAcess(){
    Access keys = new Access();
    keys.setPrivateAccess(privadaRsa);
    keys.setPublicAccess(publicaRsa);
    keys.setSymmetricCode(llaveSimetrica);
    keys.setAuthenticationHashCode(hash);

    log.info(keys.toString());
    log.info(String.valueOf(keys.equals(keys)));
    log.info(String.valueOf(keys.hashCode()));

  }


}

package com.gs.ftt.cipher.algorithms.rsa.ecb;

import com.gs.ftt.cipher.common.FakeObjectFactoryTest;
import com.gs.ftt.cipher.common.ObjetoATest;
import com.gs.ftt.cipher.algorithms.rsa.KeyUtil;

import org.apache.commons.lang3.SerializationUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import java.security.KeyPair;

import static org.mockito.Mockito.*;

public class RsaEcbCipherToolTest {

    private String llavePublica;
    private String llavePrivada;

    @BeforeEach
    void setUp() throws Exception {
        // Asignar a las variables de instancia (quitar String)
        this.llavePublica = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2LP2v58uVw7iH/bYFSZnl8HOy3VBM1u" +
                "+/GFOuwBnMT" +
                "KoZ/B3s8RQPDB+YTVM9TpIuMe9QasmrcaVp3DLa2ekVsTKSqPvMrLsvsorY8dESX1IqinSWjX7NCLZjf+pDK2FV81UfFdalInwh" +
                "8RJUkh+ekScdfmz3noLyvK8gHPCTlVvdf6drWDZzTYttjy2wsN2shIpgZ6PTWy4s1213SRJPvXa98MV3O3XYEqHAlCL6kUo0uSL" +
                "iLr0TUqcByRbC/z8N8CdrRmX5YBk/C3ll1oJG9c5xGw36y6IfXz3IGaUwxiOct/5QXUxWdNqieRjmOZ9OH1V169qpVFudnpAUYYGZQIDAQAB";

        this.llavePrivada = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQDYs/a" +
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
    }
    @Test
    void testEncrypt_ValidObject_ShouldEncryptFields() {
        // Arrange
        RsaEcbCipherTool encryptTool = new RsaEcbCipherTool(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = FakeObjectFactoryTest.getObject();
        ObjetoATest original = (ObjetoATest) SerializationUtils.clone(objeto);

        // Act
        encryptTool.encrypt(objeto);

        // Assert
        Assertions.assertThat(objeto).isNotEqualTo(original);
        Assertions.assertThat(objeto).usingRecursiveComparison().isNotEqualTo(original);
    }

    @Test
    void testEncrypt_NullObject_ShouldHandleGracefully() {
        // Arrange
        RsaEcbCipherTool encryptTool = new RsaEcbCipherTool(llavePublica, Cipher.ENCRYPT_MODE);

        // Act & Assert
        Assertions.assertThatCode(() -> encryptTool.encrypt(null))
                .doesNotThrowAnyException();
    }

    @Test
    void testEncrypt_ObjectWithNullFields_ShouldHandleCorrectly() {
        // Arrange
        RsaEcbCipherTool encryptTool = new RsaEcbCipherTool(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = new ObjetoATest();
        objeto.setCadena(null);

        // Act & Assert
        Assertions.assertThatCode(() -> encryptTool.encrypt(objeto))
                .doesNotThrowAnyException();
    }


    @Test
    void testDecrypt_WithEncryptMode_ShouldEncryptData() {
        // Arrange
        RsaEcbCipherTool decryptTool = new RsaEcbCipherTool(llavePublica, Cipher.ENCRYPT_MODE);
        ObjetoATest objeto = FakeObjectFactoryTest.getObject();
        ObjetoATest original = (ObjetoATest) SerializationUtils.clone(objeto);

        // Act
        decryptTool.decrypt(objeto);

        // Assert
        // Como decrypt() llama a encrypt(), debería cifrar los datos
        Assertions.assertThat(objeto).isNotEqualTo(original);
    }

    @Test
    void testDecrypt_NullObject_ShouldHandleGracefully() {
        // Arrange
        RsaEcbCipherTool decryptTool = new RsaEcbCipherTool(llavePrivada, Cipher.DECRYPT_MODE);

        // Act & Assert
        Assertions.assertThatCode(() -> decryptTool.decrypt(null))
                .doesNotThrowAnyException();
    }

    @Test
    void testDecrypt_ObjectWithNullFields_ShouldHandleCorrectly() {
        // Arrange
        RsaEcbCipherTool decryptTool = new RsaEcbCipherTool(llavePrivada, Cipher.DECRYPT_MODE);
        ObjetoATest objeto = new ObjetoATest();
        objeto.setCadena(null);

        // Act & Assert
        Assertions.assertThatCode(() -> decryptTool.decrypt(objeto))
                .doesNotThrowAnyException();
    }


}
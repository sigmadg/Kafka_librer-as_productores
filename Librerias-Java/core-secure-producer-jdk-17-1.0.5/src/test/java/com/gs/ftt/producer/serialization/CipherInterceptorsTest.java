package com.gs.ftt.producer.serialization;

import com.gs.ftt.cipher.algorithms.aes.AesCipherTool;
import com.gs.ftt.cipher.algorithms.fpe.FpeCipherTool;
import com.gs.ftt.cipher.algorithms.rsa.RsaCipherTool;
import com.gs.ftt.cipher.exception.CryptoException;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.producer.interceptors.CipherInterceptors;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

@ExtendWith(MockitoExtension.class)
public class CipherInterceptorsTest {

  private Access access;
  private ProducerRecord<Object, Object> producerRecord;
  @BeforeEach
  public void setup() {
    this.producerRecord = Mockito.mock(ProducerRecord.class);

    this.access = new Access();
    access.setAccessId("accessId");
  }
  public void stubProducerRecord(){
    Mockito.when(producerRecord.value()).thenReturn("value");
    Mockito.when(producerRecord.key()).thenReturn("key");
    Mockito.when(producerRecord.topic()).thenReturn("topic");
  }

  @Test
  public void interceptorTest(){
    this.stubProducerRecord();
    AesCipherTool aesCipherTool = Mockito.mock(AesCipherTool.class);


    try(MockedStatic<CipherSingleton> cipherSingleton = Mockito.mockStatic(CipherSingleton.class)){

      cipherSingleton.when(()->{
        CipherSingleton.getInstance(ArgumentMatchers.anyString());
      }).thenReturn(aesCipherTool);

      cipherSingleton.when(()->{
        CipherSingleton.getCurrentCipherId();
      }).thenReturn("current-key-id");


      CipherInterceptors.AesInterceptor interceptor = new CipherInterceptors.AesInterceptor();

      interceptor.onSend(this.producerRecord);

    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }

  }

  @Test
  public void interceptorRsaTest(){
    this.stubProducerRecord();
    RsaCipherTool cipherTool = Mockito.mock(RsaCipherTool.class);

    try(MockedStatic<CipherSingleton> cipherSingleton = Mockito.mockStatic(CipherSingleton.class)){

      cipherSingleton.when(()->{
        CipherSingleton.getInstance(ArgumentMatchers.anyString());
      }).thenReturn(cipherTool);

      cipherSingleton.when(()->{
        CipherSingleton.getCurrentCipherId();
      }).thenReturn("current-key-id");


      CipherInterceptors.RsaInterceptor interceptor = new CipherInterceptors.RsaInterceptor();

      interceptor.onSend(this.producerRecord);

    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }

  }

  @Test
  public void interceptorFpeTest(){
    this.stubProducerRecord();
    FpeCipherTool cipherTool = Mockito.mock(FpeCipherTool.class);


    try(MockedStatic<CipherSingleton> cipherSingleton = Mockito.mockStatic(CipherSingleton.class)){

      cipherSingleton.when(()->{
        CipherSingleton.getInstance(ArgumentMatchers.anyString());
      }).thenReturn(cipherTool);

      cipherSingleton.when(()->{
        CipherSingleton.getCurrentCipherId();
      }).thenReturn("current-key-id");


      CipherInterceptors.FpeInterceptor interceptor = new CipherInterceptors.FpeInterceptor();

      interceptor.onSend(this.producerRecord);

    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }

  }

  @Test
  public void interceptorNoKeysTest(){
    Mockito.when(producerRecord.key()).thenReturn("key");
    Mockito.when(producerRecord.topic()).thenReturn("topic");

    try(MockedStatic<CipherSingleton> cipherSingleton = Mockito.mockStatic(CipherSingleton.class)){


      cipherSingleton.when(()->{
        CipherSingleton.getCurrentCipherId();
      }).thenReturn(null);


      CipherInterceptors.FpeInterceptor interceptor = new CipherInterceptors.FpeInterceptor();

      ProducerRecord<Object, Object> result = interceptor.onSend(this.producerRecord);

      Assertions.assertThat(result.value()).isEqualTo(KafkaConstants.NO_KEYS_FLAG);

    }


  }

  @Test
  public void interceptorEncryptExceptionTest(){
    Mockito.when(producerRecord.value()).thenReturn("value");
    Mockito.when(producerRecord.topic()).thenReturn("topic");
    FpeCipherTool cipherTool = Mockito.mock(FpeCipherTool.class);

    Mockito.doThrow(CryptoException.class).when(cipherTool).encrypt(ArgumentMatchers.any());

    try(MockedStatic<CipherSingleton> cipherSingleton = Mockito.mockStatic(CipherSingleton.class)){

      cipherSingleton.when(()->{
        CipherSingleton.getInstance(ArgumentMatchers.anyString());
      }).thenReturn(cipherTool);

      cipherSingleton.when(()->{
        CipherSingleton.getCurrentCipherId();
      }).thenReturn("current-key-id");


      CipherInterceptors.FpeInterceptor interceptor = new CipherInterceptors.FpeInterceptor();

      interceptor.onSend(this.producerRecord);

    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }

  }

  @Test
  public void emptyMethodsTest(){


    try(MockedStatic<CipherSingleton> cipherSingleton = Mockito.mockStatic(CipherSingleton.class)){

      CipherInterceptors.FpeInterceptor interceptor = new CipherInterceptors.FpeInterceptor();

      interceptor.configure(Map.of("kay", "value"));
      interceptor.onAcknowledgement(Mockito.mock(RecordMetadata.class), Mockito.mock(Exception.class));
      interceptor.close();

    }
    catch (Exception e){
      e.printStackTrace();
      throw e;
    }

  }


}

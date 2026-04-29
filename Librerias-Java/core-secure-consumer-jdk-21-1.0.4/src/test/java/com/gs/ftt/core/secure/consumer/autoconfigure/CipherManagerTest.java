package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.core.secure.consumer.autoconfigure.mocks.FakeObjectFactoryTest;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerConfigException;
import com.gs.ftt.core.secure.consumer.model.CacheKey;
import com.gs.ftt.core.secure.consumer.model.GlobalProperties;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import com.gs.ftt.streaming.common.model.ConsumerProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
@Slf4j
public class CipherManagerTest {

  @Test
  public void startKeysTableTest(){


    Cache< CacheKey, AbstractCipherTool> cache = Caffeine.newBuilder().expireAfterWrite(1, TimeUnit.DAYS).build();
    GlobalProperties globalProperties = new GlobalProperties();
    globalProperties.setDefaultConsumerProperties(new ConsumerProperties());
    Access access = FakeObjectFactoryTest.getAccess();
    globalProperties.setApplicationId("application-id-precondition");
    globalProperties.setTaskKeyApplicationId("key-task-application-id");
    try(MockedConstruction<StreamsBuilder> streamsBuilder = Mockito.mockConstruction(StreamsBuilder.class);
        MockedConstruction<KafkaStreams> kafkaStreams = Mockito.mockConstruction(KafkaStreams.class, (mock, context)->{


          ReadOnlyKeyValueStore<String, Access> view = Mockito.mock(ReadOnlyKeyValueStore.class);

          Mockito.when(view.get(ArgumentMatchers.anyString())).thenReturn(access);
          Mockito.when(mock.store(ArgumentMatchers.any(StoreQueryParameters.class))
          ).thenReturn(view);
        })){

      CipherManager cipherManager = new CipherManager(cache, globalProperties);
      cipherManager.startKeysTable();
      Access accesResult = cipherManager.getAccesos("key");

      Assertions.assertThat(accesResult).usingRecursiveComparison().isEqualTo(access);

      AbstractCipherTool aesCipher = cipherManager.cipherEntranceTool(KafkaConstants.AES, access);
      AbstractCipherTool rsaCipher = cipherManager.cipherEntranceTool(KafkaConstants.RSA, access);
      AbstractCipherTool fpeCipher = cipherManager.cipherEntranceTool(KafkaConstants.FPE, access);

      AbstractCipherTool aesCipherCached = cipherManager.cipherEntranceTool(KafkaConstants.AES, access);
      AbstractCipherTool rsaCipherCached = cipherManager.cipherEntranceTool(KafkaConstants.RSA, access);
      AbstractCipherTool fpeCipherCached = cipherManager.cipherEntranceTool(KafkaConstants.FPE, access);

      Assertions.assertThat(aesCipher).usingRecursiveComparison().ignoringFields("aesKey", "cipherThreadLocal").isEqualTo(aesCipherCached);
      Assertions.assertThat(rsaCipher).usingRecursiveComparison().isEqualTo(rsaCipherCached);
      Assertions.assertThat(fpeCipher).usingRecursiveComparison().isEqualTo(fpeCipherCached);

      Assertions.assertThatExceptionOfType(SecureConsumerConfigException.class).isThrownBy(()->{
        cipherManager.cipherEntranceTool("invalid-algorithm", access);
      });


      Assertions.assertThatNoException().isThrownBy(cipherManager::close);


    }

  }



}

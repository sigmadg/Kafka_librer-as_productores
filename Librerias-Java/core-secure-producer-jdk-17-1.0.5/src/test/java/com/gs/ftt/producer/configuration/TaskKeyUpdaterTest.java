package com.gs.ftt.producer.configuration;

import com.gs.ftt.cipher.algorithms.aes.AesCipherTool;
import com.gs.ftt.cipher.algorithms.fpe.FpeCipherTool;
import com.gs.ftt.cipher.algorithms.rsa.RsaCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.producer.exception.SecureProducerConfigException;
import com.gs.ftt.producer.exception.SecureProducerException;
import com.gs.ftt.producer.mocks.FakeIteratorTest;
import com.gs.ftt.producer.models.GlobalProducerProperties;
import com.gs.ftt.producer.serialization.CipherSingleton;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerGroupMetadata;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
@Slf4j
@ExtendWith(MockitoExtension.class)
public class TaskKeyUpdaterTest {

  public TaskKeyUpdater taskKeyUpdater;
  private KeyTaskConfigSync keyTaskConfigSync;
  private Properties properties;

  @BeforeEach
  public void setUp() {

    this.properties = new Properties();
    this.keyTaskConfigSync = new KeyTaskConfigSync();


  }

  @Test
  public void constructorxception(){

    Properties properties = new Properties();
    GlobalProducerProperties globalProperties = Mockito.mock(GlobalProducerProperties.class);
    KeyTaskConfigSync keyTaskConfigSync = Mockito.mock(KeyTaskConfigSync.class);
    Assertions.assertThatExceptionOfType(SecureProducerConfigException.class).isThrownBy(()->{
      new TaskKeyUpdater(properties, globalProperties, keyTaskConfigSync);
    });
  }

  @Test
  public void stopOnEmtpyPartitionsTest(){

    Properties properties = new Properties();
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    KeyTaskConfigSync keyTaskConfigSync = Mockito.mock(KeyTaskConfigSync.class);

    globalProperties.setWaitKeyUpdater(false);

    try(MockedConstruction<KafkaConsumer> kafkaConsumer = Mockito.mockConstruction(KafkaConsumer.class)){
      TaskKeyUpdater updater = new TaskKeyUpdater(properties, globalProperties, keyTaskConfigSync);
      Assertions.assertThatNoException().isThrownBy(()->{
        updater.stopOnEmptyPartitions(false);
      });
    }
    catch (Exception exception){
      log.info(exception.getMessage());
    }
  }

  @Test
  public void stopOnEmtpyPartitionExceptionInterruptedTest() throws InterruptedException {

    Properties properties = new Properties();
    GlobalProducerProperties globalProperties = new GlobalProducerProperties();
    KeyTaskConfigSync keyTaskConfigSync = Mockito.mock(KeyTaskConfigSync.class);
    Mockito.doThrow(new InterruptedException()).when(keyTaskConfigSync).finish(ArgumentMatchers.anyBoolean());

    globalProperties.setWaitKeyUpdater(true);

    try(MockedConstruction<KafkaConsumer> kafkaConsumer = Mockito.mockConstruction(KafkaConsumer.class)){
      TaskKeyUpdater updater = new TaskKeyUpdater(properties, globalProperties, keyTaskConfigSync);
      Assertions.assertThatExceptionOfType(SecureProducerException.class).isThrownBy(()->{
        updater.stopOnEmptyPartitions(false);
      });
    }
    catch (Exception exception){
      log.info("Error running test {}", exception.getMessage());
    }
  }

  @Test
  public void testRun(){

    TopicPartition partition = Mockito.mock(TopicPartition.class);
    TopicPartition partition2 = Mockito.mock(TopicPartition.class);

    ConsumerGroupMetadata consumerGroupMetadata = Mockito.mock(ConsumerGroupMetadata.class);

    Set<TopicPartition> topicPartitions = Set.of(partition);

    Map<TopicPartition, Long> endOffsets = Map.of(partition, 1L, partition2, 0L);

    ConsumerRecord consumerRecord = Mockito.mock(ConsumerRecord.class);

    FakeIteratorTest fakeIterator = new FakeIteratorTest(consumerRecord);
    ConsumerRecords consumerRecords = Mockito.mock(ConsumerRecords.class);
    Mockito.when(consumerRecords.iterator()).thenReturn(fakeIterator);
    Map<TopicPartition, List<ConsumerRecord<Object, Object>>> recordsMap =
        Map.of(partition,List.of(consumerRecord));
    ReflectionTestUtils.setField(consumerRecords, "records", recordsMap);

    try(MockedConstruction<KafkaConsumer> kafkaConsumer = Mockito.mockConstruction(KafkaConsumer.class,
        (mock, context)->{
          Mockito.when(mock.assignment()).thenReturn(topicPartitions);
          Mockito.when(mock.groupMetadata()).thenReturn(consumerGroupMetadata);
          Mockito.when(mock.endOffsets(ArgumentMatchers.any(Set.class))).thenReturn(endOffsets);
          Mockito.when(mock.poll(ArgumentMatchers.any(Duration.class))).thenReturn(consumerRecords);

        });
    ){
      this.taskKeyUpdater = new TaskKeyUpdater(this.properties,new GlobalProducerProperties(), this.keyTaskConfigSync);
      Thread threadTest = new Thread(this.taskKeyUpdater);
      threadTest.start();
      this.keyTaskConfigSync.start();
      Assertions.assertThat(this.keyTaskConfigSync.isSuccess()).isTrue();
      this.taskKeyUpdater.stop();
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  public void notEnoughPartitionsTest(){

    ConsumerGroupMetadata consumerGroupMetadata = Mockito.mock(ConsumerGroupMetadata.class);

    Set<TopicPartition> topicPartitions = new HashSet<>();


    try(MockedConstruction<KafkaConsumer> kafkaConsumer = Mockito.mockConstruction(KafkaConsumer.class,
        (mock, context)->{
          Mockito.when(mock.assignment()).thenReturn(topicPartitions);
          Mockito.when(mock.groupMetadata()).thenReturn(consumerGroupMetadata);
        });
    ){
      this.taskKeyUpdater = new TaskKeyUpdater(this.properties, new GlobalProducerProperties(), this.keyTaskConfigSync);
      Thread threadTest = new Thread(this.taskKeyUpdater);
      threadTest.start();
      this.keyTaskConfigSync.start();
      Assertions.assertThat(this.keyTaskConfigSync.isSuccess()).isFalse();
      this.taskKeyUpdater.shutDown();
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  public void createAesCipherTest(){
    Access access = new Access();
    try(
        MockedConstruction<AesCipherTool> aesCipher = Mockito.mockConstruction(AesCipherTool.class);
        MockedConstruction<RsaCipherTool> rsaCipher = Mockito.mockConstruction(RsaCipherTool.class);
        MockedConstruction<FpeCipherTool> fpeCipher = Mockito.mockConstruction(FpeCipherTool.class)
    ){
      Assertions.assertThatNoException().isThrownBy(()->{
        TaskKeyUpdater.createAesCipher(access);
        TaskKeyUpdater.createRsaCipher(access);
        TaskKeyUpdater.createFpeCipher(access);
      });
    }
    catch (Exception e){
    }
  }

  @Test
  public void createAesCipherErrorTest(){
    Access access = new Access();
    try(
        MockedConstruction<AesCipherTool> aesCipher = Mockito.mockConstruction(AesCipherTool.class);
        MockedConstruction<RsaCipherTool> rsaCipher = Mockito.mockConstruction(RsaCipherTool.class);
        MockedConstruction<FpeCipherTool> fpeCipher = Mockito.mockConstruction(FpeCipherTool.class);
        MockedStatic<CipherSingleton> cipherSingleton = Mockito.mockStatic(CipherSingleton.class)
    ){
      cipherSingleton.when(() -> {
        CipherSingleton.setInstance(ArgumentMatchers.any(), ArgumentMatchers.any());
      }).thenThrow(new SecureProducerConfigException("Invalid client"));

      Assertions.assertThatNoException().isThrownBy(()->{
        TaskKeyUpdater.createAesCipher(access);
        TaskKeyUpdater.createRsaCipher(access);
        TaskKeyUpdater.createFpeCipher(access);
      });
    }
    catch (Exception e){
    }
  }

}

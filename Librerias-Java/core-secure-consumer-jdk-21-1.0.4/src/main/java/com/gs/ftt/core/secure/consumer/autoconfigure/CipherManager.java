package com.gs.ftt.core.secure.consumer.autoconfigure;

import com.github.benmanes.caffeine.cache.Cache;
import com.gs.ftt.cipher.algorithms.aes.AesCipherTool;
import com.gs.ftt.cipher.algorithms.fpe.FpeCipherTool;
import com.gs.ftt.cipher.algorithms.rsa.RsaCipherTool;
import com.gs.ftt.cipher.common.AbstractCipherTool;
import com.gs.ftt.cipher.model.Access;
import com.gs.ftt.core.secure.consumer.exception.SecureConsumerConfigException;
import com.gs.ftt.core.secure.consumer.model.CacheKey;
import com.gs.ftt.core.secure.consumer.model.GlobalProperties;
import com.gs.ftt.core.secure.consumer.serialization.serde.LlaveSerde;
import com.gs.ftt.streaming.common.constant.KafkaConstants;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.state.KeyValueStore;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;

import javax.crypto.Cipher;
import java.util.Properties;

public class CipherManager {

  private static final String KEY_STORE_NAME = "ACCESOS";
  private final Cache<CacheKey, AbstractCipherTool> cache;
  private ReadOnlyKeyValueStore<String, Access> view;
  private final StreamsBuilder streamsBuilder;

  private KafkaStreams streams;
  private final GlobalProperties libProperties;

  public CipherManager(Cache<CacheKey, AbstractCipherTool> cache, GlobalProperties libProperties){
    this.libProperties = libProperties;
    this.cache = cache;
    this.streamsBuilder = new StreamsBuilder();
  }

  public void startKeysTable() {
    // Crear el KTable para las llaves de seguridad
    this.streamsBuilder.globalTable(
        this.libProperties.getSecurityTopic(),
        Materialized.<String, Access, KeyValueStore<Bytes, byte[]>>as(CipherManager.KEY_STORE_NAME)
            .withKeySerde(new Serdes.StringSerde())
            .withValueSerde(new LlaveSerde())
    );

    // Configuración de propiedades para la aplicación Kafka Streams

    Properties tableProperties = this.libProperties.getStreamProperties();

    // Construir y arrancar la topología de Kafka Streams
    this.streams = new KafkaStreams(this.streamsBuilder.build(), tableProperties);

    streams.start();

    this.view = this.streams.store(StoreQueryParameters.fromNameAndType(CipherManager.KEY_STORE_NAME,
        QueryableStoreTypes.keyValueStore()));


  }

  public AbstractCipherTool cipherEntranceTool(String algorithm, Access keyInfo) {
    CacheKey cacheKey = new CacheKey(keyInfo, algorithm);
    switch (cacheKey.getAlgoritmo()) {
      case KafkaConstants.AES:
        return
            this.cache.get(cacheKey, key ->
                new AesCipherTool(keyInfo.getSymmetricCode(), keyInfo.getAuthenticationHashCode(), Cipher.DECRYPT_MODE)
            );
      case KafkaConstants.RSA:
        return this.cache.get(cacheKey, key ->
            new RsaCipherTool(keyInfo.getPrivateAccess(), Cipher.DECRYPT_MODE)
        );
      case KafkaConstants.FPE:
        return this.cache.get(cacheKey, key ->
            new FpeCipherTool(keyInfo.getKey(), keyInfo.getTweak(), keyInfo.getAlphabet(), Cipher.DECRYPT_MODE)
        );
      default:
        throw new SecureConsumerConfigException("Método de cifrado inválido");
    }
  }

  public Access getAccesos(String id){
    return  this.view.get(id);
  }

  public void close(){
    this.streams.close();
  }


}

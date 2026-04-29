package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.algorithms.enums.Algorithm;

import com.gs.ftt.cipher.factory.AesCipherFactory;
import com.gs.ftt.cipher.factory.AesCipherGcmFactory;
import com.gs.ftt.cipher.factory.EciesCipherFactory;
import com.gs.ftt.cipher.factory.FernetCipherFactory;
import com.gs.ftt.cipher.factory.ObjectCipherFactory;
import com.gs.ftt.cipher.factory.RsaCipherFactory;
import com.gs.ftt.cipher.factory.RsaEcbCipherFactory;
import com.gs.ftt.cipher.model.Access;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Yorbin Nuñez Martinez
 */

public class ManagerFactoryCipher {
  private Map<Algorithm, ObjectCipher> mapObject = new ConcurrentHashMap<>();
  private Map<Algorithm, ObjectCipherFactory> factoryMap = new ConcurrentHashMap<>();
  protected Access access;
  protected int modo;

  public ManagerFactoryCipher(Access access, int modo) {
    this.access = access;
    this.modo = modo;
    init();
  }

  private void init() {
    factoryMap.put(Algorithm.RSA_ECB_OAEPWITHSHA_256ANDMGF1PADDING, new RsaCipherFactory());
    factoryMap.put(Algorithm.AES_CBC_PKCS5PADDING, new AesCipherFactory());
    factoryMap.put(Algorithm.ECIES_BC, new EciesCipherFactory());
    factoryMap.put(Algorithm.FERNET, new FernetCipherFactory());
    factoryMap.put(Algorithm.AES_GCM_NOPADDING, new AesCipherGcmFactory());
    factoryMap.put(Algorithm.RSA_ECB_PKCS1PADDING, new RsaEcbCipherFactory());
  }


  public ObjectCipher getCipher(Algorithm algorithm) {
    this.mapObject.computeIfAbsent(algorithm, newAlgorithm ->
      factoryMap.get(newAlgorithm).createCipher(this.modo, access)
    );

    return mapObject.get(algorithm);
  }

}

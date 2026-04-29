package com.gs.ftt.producer.interceptors;

import com.gs.ftt.streaming.common.constant.KafkaConstants;

public final class CipherInterceptors {

  public static class RsaInterceptor extends AbstractCipherInterceptor{
    public RsaInterceptor(){
      super(KafkaConstants.RSA);
    }
  }
  public static class AesInterceptor extends AbstractCipherInterceptor{
    public AesInterceptor(){
      super(KafkaConstants.AES);
    }
  }
  public static class FpeInterceptor extends AbstractCipherInterceptor{
    public FpeInterceptor(){
      super(KafkaConstants.FPE);
    }
  }
  private CipherInterceptors(){
    // Empty constructor
  }

}

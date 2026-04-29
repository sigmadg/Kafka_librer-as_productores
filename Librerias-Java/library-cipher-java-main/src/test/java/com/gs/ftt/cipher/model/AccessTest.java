package com.gs.ftt.cipher.model;

import org.junit.jupiter.api.Test;

class AccessTest {

  @Test
  void getAccess() {
    Access access= new Access();
    access.setPublicAccess("123");
    access.setAuthenticationHashCode("123");
    access.setAccessId("123");
    access.setPrivateAccess("123");
    Access build= Access.builder().accessId("12").publicAccess("11").privateAccess("11").build();
    build.getAccessId();
    build.getPublicAccess();
    build.getPrivateAccess();
    build.getSymmetricCode();
    build.getAuthenticationHashCode();


  }

}
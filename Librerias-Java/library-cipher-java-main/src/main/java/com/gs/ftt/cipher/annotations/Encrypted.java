package com.gs.ftt.cipher.annotations;

import com.gs.ftt.cipher.algorithms.enums.Algorithm;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Encrypted
 * @author Angel Santander / Yorbin Nuñez
 * @ultimaModificacion - enero 2023
 * @version: V1.0.0.1
 * @description: Encrypted
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Encrypted {
  Algorithm algorithm ()  default Algorithm.RSA_ECB_OAEPWITHSHA_256ANDMGF1PADDING;

}

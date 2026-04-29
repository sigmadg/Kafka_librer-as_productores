package com.gs.ftt.core.secure.consumer.model;


import com.gs.ftt.cipher.model.Access;

@lombok.Setter
@lombok.Getter
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
@lombok.EqualsAndHashCode
public class CacheKey {

  Access accesos;
  String algoritmo;

}

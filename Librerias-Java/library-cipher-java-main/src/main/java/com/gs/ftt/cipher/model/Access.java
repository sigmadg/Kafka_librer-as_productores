package com.gs.ftt.cipher.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
@Builder
public class Access
{
  @JsonAlias(value = {"idAcceso", "accessId"})
  @JsonProperty("idAcceso")
  private String accessId;
  @JsonAlias(value = {"accesoPrivado", "privateAccess"})
  @JsonProperty("accesoPrivado")
  private String privateAccess;
  @JsonAlias(value = {"accesoPublico", "publicAccess"})
  @JsonProperty("accesoPublico")
  private String publicAccess;
  @JsonAlias(value = {"accesoSimetrico", "symmetricCode"})
  @JsonProperty("accesoSimetrico")
  private String symmetricCode;
  @JsonAlias(value = {"codigoAutentificacionHash", "authenticationHashCode"})
  @JsonProperty("codigoAutentificacionHash")
  private String authenticationHashCode;
  // Initialization vector
  @JsonAlias(value = {"vectorIv", "initializationVector"})
  @JsonProperty("vectorIv")
  private String initializationVector;
  // key
  @JsonAlias(value = {"key", "llave"})
  @JsonProperty("key")
  private String key;
  // tweak
  @JsonAlias(value = {"tweak"})
  @JsonProperty("tweak")
  private String tweak;
  // alphabet
  @JsonProperty("alfabeto")

  @JsonAlias(value = {"alfabeto", "alphabet"})
  private String alphabet;
  // stringKey
  @JsonProperty("accesoSimetricoFernet")
  @JsonAlias(value = {"accesoSimetricoFernet", "symmetricCodeFernet"})
  private String symmetricCodeFernet;
  @JsonProperty("timeToLive")
  @JsonAlias(value = {"timeToLive", "tiempoDeVida"})
  private Long timeToLive;
}

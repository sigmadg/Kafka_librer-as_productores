package com.gs.ftt.cipher.common;


import com.gs.ftt.cipher.algorithms.enums.Algorithm;
import com.gs.ftt.cipher.annotations.Encrypted;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Yorbin Nuñez Martinez
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ContactoDtoTest {
  @Encrypted(algorithm = Algorithm.AES_CBC_PKCS5PADDING)
  private String numeroTelefono;
  @Encrypted(algorithm = Algorithm.RSA_ECB_OAEPWITHSHA_256ANDMGF1PADDING)
  private String correo;

}

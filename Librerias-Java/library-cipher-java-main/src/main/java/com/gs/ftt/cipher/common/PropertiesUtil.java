package com.gs.ftt.cipher.common;
import com.gs.ftt.cipher.exception.CryptoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Slf4j
@Component
public final class PropertiesUtil {
  private static Properties properties;
  private PropertiesUtil() {
  }

  private static void loadProperties() {
    if (ObjectUtils.isEmpty(properties)) {
      properties = new Properties();
      try (InputStream input = new ClassPathResource("cipher.properties").getInputStream()) {
        properties.load(input);
      }
      catch (IOException e) {
        log.error("Error loading cipher.properties: {}", e.getMessage());
        throw new CryptoException("Error loading properties securely");
      }
      catch (SecurityException se) {
        log.error("Unauthorized attempt to access properties file: {}", se.getMessage());
        throw new CryptoException("Unauthorized access to properties");
      }
    }
  }

  public static String getProperty(String key) {
    loadProperties();
    return properties.getProperty(key);
  }
}

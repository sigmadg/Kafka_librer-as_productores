package com.gs.ftt.streaming.common.util;

import com.gs.ftt.streaming.common.exception.SourcesProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@ExtendWith(SpringExtension.class)
@TestPropertySource("classpath:test-source.properties")
public class SourcesUtilTest {
  @Autowired
  private ConfigurableEnvironment environment;

  private SourcesUtil sourcesUtil;



  @BeforeEach
  public void setUp(){
    this.sourcesUtil = new SourcesUtil(environment);
  }

  @Test
  public void testOrderSoures(){
    List<MapPropertySource> sources = this.sourcesUtil.orderSoures(environment);
    Assertions.assertThat(sources.size()).isEqualTo(2);
  }
  /**
   * Ensures that a specific property is added when it contains a prefix
   */
  @Test
  public void testLoadConfig(){
    String prefix = "global-producer";
    String propiedad = "enabled-beans";
    Map<String, Object> propiedades = new HashMap<>();
    this.sourcesUtil.loadConfig(prefix, propiedades);

    Assertions.assertThat(propiedades).containsKey(propiedad);
  }

  /**
   * Ensures that a property which value it's a list is correctly added
   */
  @Test
  public void testLisYamltLoadConfig(){
    ResourcePropertySource propertySource = Mockito.mock(ResourcePropertySource.class);
    String prefix = "global-producer";
    String propiedad = "list-example";
    Map<String, Object> propiedades = new HashMap<>();
    this.sourcesUtil.loadConfig(prefix, propiedades);
    Assertions.assertThat(propiedades).containsKey(propiedad);
  }

  /**
   * Example simple list from application.properties
   */
  @Test
  public void testListLoadConfig(){
    String prefix = "global-producer";
    String propiedad = "simple-list-example";
    Map<String, Object> propiedades = new HashMap<>();
    this.sourcesUtil.loadConfig(prefix, propiedades);
    Assertions.assertThat(propiedades).containsKey(propiedad);
  }

  /**
   * Asserts property is not loaded
   */
  @Test
  public void testLoadConfigNot(){
    ResourcePropertySource propertySource = Mockito.mock(ResourcePropertySource.class);
    String prefix = "global-producer";
    String key = "otra-cosa";

    Map<String, Object> propiedades = new HashMap<>();
    this.sourcesUtil.loadConfig(prefix, propiedades);

    Assertions.assertThat(propiedades).doesNotContainKey(key);

  }

  /**
   * Ensures that the configuration was added to the group
   */
  @Test
  public void testLoadGroupConfig(){
    String prefix = "secure-producer";
    String grupo = "user-add";
    String propiedad = "topic";

    Map<String, Map<String, Object>> propiedades = new HashMap<>();
    this.sourcesUtil.loadGroupConfig(prefix, propiedades);

    Assertions.assertThat(propiedades).containsKey(grupo);
    Assertions.assertThat(propiedades.get(grupo)).containsKey(propiedad);

  }

  @Test
  public void testLoadGroupConfigNotPrefix(){
    String prefix = "prefix";
    String key = "otra-cosa";
    Map<String, Map<String, Object>> propiedades = new HashMap<>();
    this.sourcesUtil.loadGroupConfig(prefix, propiedades);
    Assertions.assertThat(propiedades).isEmpty();
  }

  @Test
  public void testLoadGroupConfigNotGroup(){
    String prefix = "global-producer";
    String grupo = "grupo-1";
    Map<String, Map<String, Object>> propiedades = new HashMap<>();
    Assertions.assertThatExceptionOfType(SourcesProcessingException.class).isThrownBy(
        ()->{
          this.sourcesUtil.loadGroupConfig(prefix, propiedades);
        }
    );
  }

  @Test
  @DisplayName("list of objects validation")
  void testHandleListOfObjects() {
    Map<String, Object> propiedades = new HashMap<>();
    this.sourcesUtil.handleListOfObject("prueba[0].key", "valor x", propiedades);
    this.sourcesUtil.handleListOfObject("prueba[0].value", "valor y", propiedades);

    this.sourcesUtil.handleListOfObject("prueba[1].key", "valor a", propiedades);
    this.sourcesUtil.handleListOfObject("prueba[1].value", "valor b", propiedades);

    log.info(propiedades.toString());
  }

  @Test
  void testOrderOnce() {
    String prefix = "global-producer";
    String prefixGroup = "secure-producer";

    Map<String, Map<String, Object>> groupPorperties = new HashMap<>();
    Map<String, Object> properties = new HashMap<>();
    this.sourcesUtil.loadConfig(prefix, properties);
    this.sourcesUtil.loadGroupConfig(prefixGroup, groupPorperties);
  }


  @Test
  void testConfigConsumer(){
    SourcesUtil.ConfigConsumer configConsumer = new SourcesUtil.ConfigConsumer("prefix", null, null);
    Assertions.assertThatExceptionOfType(SourcesProcessingException.class).isThrownBy(
        ()->{
          configConsumer.accept("x");
        }
    );

  }

}

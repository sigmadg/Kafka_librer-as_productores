package com.gs.ftt.streaming.common.util;

import com.gs.ftt.streaming.common.constant.StringProperties;
import com.gs.ftt.streaming.common.exception.SourcesProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.env.OriginTrackedMapPropertySource;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public final class SourcesUtil {


  private static final Pattern OBJECT_LIST_PATTERN_YML = Pattern.compile("^([\\w-]+)\\[(\\d+)](?:\\.([\\w-]+))?$");

  private Map<String, String> keyTable;
  private Map<String, String> valueTable;
  private final Environment environment;
  private List<MapPropertySource> orderedSources;
  private String currentSource;
  private boolean ordered;

  protected static class ConfigConsumer implements Consumer<String>
  {
    private final String prefix;
    private final SourcesUtil sourcesUtil;
    private final Map<String, Object> map;

    public ConfigConsumer(String prefix, SourcesUtil sourcesUtil, Map<String, Object> map){
      this.prefix = prefix;
      this.sourcesUtil = sourcesUtil;
      this.map = map;
    }
    @Override
    public void accept(String key) {
      try{
        String propertyName = key.substring(prefix.length() + 1);
        this.sourcesUtil.setValue(propertyName, key, this.map);
      }
      catch (StringIndexOutOfBoundsException exception){
        log.debug("Inconvenient reading property invalid format {} {}", key, String.valueOf(exception));
        throw new SourcesProcessingException();
      }
    }
  }

  protected static class ConfigGroupConsumer implements Consumer<String>
  {
    private final String prefix;
    private final SourcesUtil sourcesUtil;
    private final Map<String, Map<String, Object>> map;

    public ConfigGroupConsumer(String prefix, SourcesUtil sourcesUtil, Map<String, Map<String, Object>> map){
      this.prefix = prefix;
      this.sourcesUtil = sourcesUtil;
      this.map = map;
    }
    @Override
    public void accept(String key) {
      int prefixLength = prefix.length() + 1;
      int indexEndGroup = key.indexOf(".", prefixLength);
      if (indexEndGroup == -1) {
        throw new SourcesProcessingException();
      }

      String group = key.substring(prefixLength, indexEndGroup);

      Map<String, Object> groupMap = this.map.computeIfAbsent(group, (String newGroup) ->
          new HashMap<>()
      );

      String config = key.substring(indexEndGroup + 1);
      this.sourcesUtil.setValue(config, key, groupMap);
    }
  }

  public SourcesUtil(Environment environment) {
    this.keyTable = new HashMap<>();
    this.valueTable = new HashMap<>();
    this.environment = environment;
    this.ordered = false;
  }

  public List<MapPropertySource> orderSoures(Environment environment) {
    this.ordered = true;
    List<MapPropertySource> sources = new ArrayList<>();

    for (PropertySource<?> propertySource : ((ConfigurableEnvironment) environment).getPropertySources()) {
      if (!(propertySource instanceof MapPropertySource)) {
        continue;
      }
      if (propertySource instanceof OriginTrackedMapPropertySource || propertySource instanceof PropertiesPropertySource)
      {
        sources.add((MapPropertySource) propertySource);
      }
    }
    return sources;
  }

  private void iterateSources(Consumer<String> consumer, String prefix) {
    this.keyTable = new HashMap<>();
    this.valueTable = new HashMap<>();
    if(!this.ordered){
      this.orderedSources = this.orderSoures(this.environment);
    }
    for(MapPropertySource source: this.orderedSources) {
      this.currentSource = source.getName();
      for (String key : source.getPropertyNames()) {
        if (!key.startsWith(prefix)) {
          continue;
        }
        consumer.accept(key);
      }
    }
  }




  public void loadConfig(String prefix, Map<String, Object> map) {
    this.iterateSources(new ConfigConsumer(prefix, this, map), prefix);
  }

  public void loadGroupConfig(String prefix, Map<String, Map<String, Object>> map) {
    this.iterateSources(new ConfigGroupConsumer(prefix, this, map), prefix);
  }

  public void setValue(String property, String key, Map<String, Object> map){
    List<String> values = this.resolveValue(key);

    if(values.size() > 1){
      map.putIfAbsent(property, values);
      return;
    }
    if (!this.handleListOfObject(property, values.get(0), map)) {
      map.putIfAbsent(property, values.get(0));
    }
  }

  public List<String> resolveValue(String key){
    String value = this.environment.getProperty(key);
    if(value == null){
      return Collections.emptyList();
    }
    if(StringProperties.NULL_STRING_REGEX.matcher(value).matches()){
      List<String> auxList = new ArrayList<>();
      auxList.add(null);
      return auxList;
    }
    List<String> values = new ArrayList<>();
    for (String item : value.split(",")) {
      values.add(item.trim().replace("\\n", "\n"));
    }
    return values;
  }

  public boolean handleListOfObject(String key, String value, Map<String, Object> map) {
    Matcher matcher = SourcesUtil.OBJECT_LIST_PATTERN_YML.matcher(key);
    if(!matcher.find()){
      return false;
    }

    if(matcher.group(3) == null){
      // Is a simple list
      String actualKey = matcher.group(1);
      int index = Integer.parseInt(matcher.group(2));
      List<String> currentList = (List<String>) map.getOrDefault(actualKey, new ArrayList<>());
      currentList.add(value);
      map.put(actualKey, currentList);
      return true;
    }
    else {
      // Is an array of hashmap
      String listKey = matcher.group(1);
      int index = Integer.parseInt(matcher.group(2));

      String objectField = matcher.group(3);

      Map<String, String> customProperties = (Map<String, String>) map.getOrDefault(listKey, new HashMap<>());
      String temporalKey = this.currentSource + listKey + index;

      if (!objectField.equals("key") && !objectField.equals("value")){
        throw new SourcesProcessingException("Invalid key " + objectField);
      }

      if(objectField.equals("key")){
        this.keyTable.put(temporalKey, value);
      }
      else{
        this.valueTable.put(temporalKey, value);
      }

      String finalValue = this.valueTable.getOrDefault(temporalKey, "");

      if(!this.keyTable.getOrDefault(temporalKey, "").isEmpty()
          && (finalValue == null || !finalValue.isEmpty())
      ){
        customProperties.putIfAbsent(this.keyTable.get(temporalKey), this.valueTable.get(temporalKey));
      }

      map.put(listKey, customProperties);

    }

    return true;
  }



}


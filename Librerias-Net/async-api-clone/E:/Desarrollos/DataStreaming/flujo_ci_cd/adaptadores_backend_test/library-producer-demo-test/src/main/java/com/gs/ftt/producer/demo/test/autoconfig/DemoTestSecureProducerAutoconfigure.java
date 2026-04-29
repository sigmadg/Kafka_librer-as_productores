package com.gs.ftt.producer.demo.test.autoconfig;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import com.gs.ftt.streaming.common.util.YamlPropertySourceFactory;

@Configuration("demo-test-producer-properties")
@PropertySource(value = "classpath:demo-test-producer-config.properties")
@PropertySource(value = "classpath:demo-test-producer-custom-config.yml", factory = YamlPropertySourceFactory.class)
public class DemoTestSecureProducerAutoconfigure {
}

package com.gs.ftt.consumer.demo.test.autoconfig;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import com.gs.ftt.streaming.common.util.YamlPropertySourceFactory;

@Configuration("demo-test-consumer-properties")
@PropertySource(value = "classpath:demo-test-consumer-config.properties")
@PropertySource(value = "classpath:demo-test-consumer-custom-config.yml", factory = YamlPropertySourceFactory.class)
public class DemoTestSecureConsumerAutoconfigure {
}

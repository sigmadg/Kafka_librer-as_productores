package com.gs.ftt.producer.configuration;

import com.gs.ftt.producer.SecureProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.List;


@Slf4j
@Component
public class ProducerServicePostProcessor implements BeanFactoryPostProcessor {

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        String[] componentBeanNames = beanFactory.getBeanNamesForAnnotation(Component.class);
        for (String componentName : componentBeanNames) {
            BeanDefinition beanDefinition = beanFactory.getBeanDefinition(componentName);
            String beanClassName = beanDefinition.getBeanClassName();
            if (beanClassName != null && !isSpringComponent(beanClassName)) {
                setSecureProducerDependency(beanDefinition, beanClassName);
            }
        }
    }

    private boolean isSpringComponent(String beanClassName) {
        if (beanClassName.startsWith("org.springframework")) {
            return true;
        }
        return false;
    }

    private void setSecureProducerDependency(BeanDefinition beanDefinition, String beanClassName) {
        String beanSecureProducerAutoconfig = "secure-producer-autoconfig";
        try {
            ClassLoader classLoader  = Thread.currentThread().getContextClassLoader();

            Class<?> clazz = classLoader.loadClass(beanClassName);
            boolean dependsOn = false;
            if (clazz.isAnnotationPresent(DependsOn.class)) {
                DependsOn AnnotationdependsOn = clazz.getAnnotation(DependsOn.class);
                List<String> dependsOnList = List.of(AnnotationdependsOn.value());
                dependsOn  = dependsOnList.contains(beanSecureProducerAutoconfig);
            }
            if (Boolean.FALSE.equals(dependsOn) && containsSecureProducerField(clazz)) {
                beanDefinition.setDependsOn(beanSecureProducerAutoconfig);
            }
        } catch (ClassNotFoundException e) {
            log.error("Class not found: " + beanClassName, e);
        }
    }

    private boolean containsSecureProducerField(Class<?> clazz) {
        for (Field field : clazz.getDeclaredFields()) {
            if (field.getType().equals(SecureProducer.class)) {
                return true;
            }
        }
        return false;
    }
}

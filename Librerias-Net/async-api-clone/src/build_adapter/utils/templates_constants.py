# Java templates (legacy)
TEMPLATE_SPRING_FACTORIES_PATH = "spring.factories.mustache"
TEMPLATE_IMPORTS_PATH = "org.springframework.boot.autoconfigure.AutoConfiguration.imports.mustache"
TEMPLATE_PRODUCER_POM_JDK_21_PATH = "producer-templates/pom.xml.mustache"
TEMPLATE_PRODUCER_POM_JDK_17_SB2_PATH = "producer-templates/pom.xml.jdk17.sb2.mustache"
TEMPLATE_PRODUCER_POM_JDK_17_SB3_PATH = "producer-templates/pom.xml.jdk17.sb3.mustache"
TEMPLATE_PRODUCER_CONFIG_CLASS_PATH = "producer-templates/ProducerConfig.java.mustache"
TEMPLATE_PRODUCER_PROPERTIES_PATH = "producer-templates/application.properties.mustache"
TEMPLATE_PRODUCER_BEAN_PROPERTIES_PATH = "producer-templates/application-bean.properties.mustache"

TEMPLATE_CONSUMER_POM_JDK_17_SB2_PATH = "consumer-templates/pom.xml.jdk17.sb2.mustache"
TEMPLATE_CONSUMER_POM_JDK_17_SB3_PATH = "consumer-templates/pom.xml.jdk17.sb3.mustache"
TEMPLATE_CONSUMER_POM_JDK_21_PATH = "consumer-templates/pom.xml.mustache"
TEMPLATE_CONSUMER_CONFIG_CLASS_PATH = "consumer-templates/ConsumerConfig.java.mustache"
TEMPLATE_CONSUMER_PROPERTIES_PATH = "consumer-templates/application.properties.mustache"
TEMPLATE_CONSUMER_BEAN_PROPERTIES_PATH = "consumer-templates/application-bean.properties.mustache"
TEMPLATE_CONSUMER_LISTENER_PATH = "consumer-templates/Listener.java.mustache"
TEMPLATE_README_PATH = "readme.md.mustache"

TEMPLATE_PRODUCER_CONFIG_YML_PATH = "producer-templates/custom-properties.yml.mustache"
TEMPLATE_CONSUMER_CONFIG_YML_PATH = "consumer-templates/custom-properties.yml.mustache"

TEMPLATE_AUTO_CONFIG = {
    "17-2": TEMPLATE_SPRING_FACTORIES_PATH,
    "17-3": TEMPLATE_IMPORTS_PATH,
    "21-2": TEMPLATE_IMPORTS_PATH,
    "21-3": TEMPLATE_IMPORTS_PATH
}

TEMPLATE_PRODUCER_POM = {
    "17-2": TEMPLATE_PRODUCER_POM_JDK_17_SB2_PATH,
    "17-3": TEMPLATE_PRODUCER_POM_JDK_17_SB3_PATH,
    "21-2": TEMPLATE_PRODUCER_POM_JDK_21_PATH,
    "21-3": TEMPLATE_PRODUCER_POM_JDK_21_PATH
}

TEMPLATE_CONSUMER_POM = {
    "17-2": TEMPLATE_CONSUMER_POM_JDK_17_SB2_PATH,
    "17-3": TEMPLATE_CONSUMER_POM_JDK_17_SB3_PATH,
    "21-2": TEMPLATE_CONSUMER_POM_JDK_21_PATH,
    "21-3": TEMPLATE_CONSUMER_POM_JDK_21_PATH
}

# .NET templates
TEMPLATE_PRODUCER_CSPROJ_PATH = "producer-templates-net/LibraryProducer.csproj.mustache"
TEMPLATE_PRODUCER_AUTOCONFIG_CS_PATH = "producer-templates-net/ProducerAutoconfig.cs.mustache"
TEMPLATE_PRODUCER_APPSETTINGS_PATH = "producer-templates-net/appsettings.json.mustache"
TEMPLATE_PRODUCER_APPSETTINGS_BEAN_PATH = "producer-templates-net/appsettings-bean.json.mustache"

TEMPLATE_CONSUMER_CSPROJ_PATH = "consumer-templates-net/LibraryConsumer.csproj.mustache"
TEMPLATE_CONSUMER_AUTOCONFIG_CS_PATH = "consumer-templates-net/ConsumerAutoconfig.cs.mustache"
TEMPLATE_CONSUMER_LISTENER_CS_PATH = "consumer-templates-net/Listener.cs.mustache"
TEMPLATE_CONSUMER_APPSETTINGS_PATH = "consumer-templates-net/appsettings.json.mustache"
TEMPLATE_CONSUMER_APPSETTINGS_BEAN_PATH = "consumer-templates-net/appsettings-bean.json.mustache"


from infrastructure.constants import PATH_SEP
from infrastructure.util import replace_path_sep
from startup import app
from library_config_vault import Application, util

TEMPLATE_PATH = replace_path_sep(app.get_environment().get_property("folders.validator_templates"))

TEMPLATE_PATH = util.expand_resource(app.module, TEMPLATE_PATH) + PATH_SEP


TMPL_PRODUCER_CONTROLLER = TEMPLATE_PATH + replace_path_sep("producer/MainController.java.mustache")
TMPL_PRODUCER_APPLICATION = TEMPLATE_PATH + replace_path_sep("producer/SimpleProducer.java")
TMPL_PRODUCER_PROPERTIES = TEMPLATE_PATH + replace_path_sep("producer/properties/application.yml.mustache")
TMPL_PRODUCER_LOCAL_PROPERTIES = TEMPLATE_PATH + replace_path_sep("producer/properties/application-local.yml")

TMPL_CONSUMER_CONTROLLER = TEMPLATE_PATH + replace_path_sep("consumer/MainConsumer.java.mustache")
TMPL_CONSUMER_APPLICATION = TEMPLATE_PATH + replace_path_sep("consumer/SimpleConsumer.java")
TMPL_CONSUMER_PROPERTIES = TEMPLATE_PATH + replace_path_sep("consumer/properties/application.yml.mustache")
TMPL_CONSUMER_LOCAL_PROPERTIES = TEMPLATE_PATH + replace_path_sep("consumer/properties/application-local.yml")
TMPL_POM_XML_JDK_21 = TEMPLATE_PATH + replace_path_sep("pom.xml.mustache")
TMPL_POM_XML_JDK_17_SB_2 = TEMPLATE_PATH + replace_path_sep("pom.xml.jdk17.sb2.mustache")
TMPL_POM_XML_JDK_17_SB_3 = TEMPLATE_PATH + replace_path_sep("pom.xml.jdk17.sb3.mustache")
TMPL_POM_XML = {
    "21-3": TMPL_POM_XML_JDK_21,
    "17-2": TMPL_POM_XML_JDK_17_SB_2,
    "17-3": TMPL_POM_XML_JDK_17_SB_3
}

def load_template(path):
    with open(path, 'r') as file_tpl:
        return file_tpl.read()


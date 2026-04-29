
import json
import re
import logging

from library_config_vault import Application
from ..config_kafka.registry.base_client  import BaseClient
from .util import replace_path_sep, create_folders
from .constants import PATH_SEP

logger = logging.getLogger('adaptador')

pattern = re.compile("^TP-([a-zA-Z\-]+)-(V\d)+-([a-zA-Z\-]+)$")



def download_schemas(base_client: BaseClient, handler=None, topics=None, output_directory=None, **kwargs):

    if topics is None:
        topics = []
    return base_client.handle_topic_schemas(topics, handler, output_directory=output_directory, **kwargs)



def config_app(app: Application):
    def add_parameter(function):
        def wrapped(*args, **kwargs):
            return function(app, *args, **kwargs)
        return wrapped
    return add_parameter

def write_schema(app: Application, schema, **kwargs):
    """
    kwargs:
        output_directory
        prettify
    """

    output_directory = replace_path_sep(kwargs.get("output_directory", app.get_environment().get_property('folders.schemas')))

    create_folders(output_directory)

    prettify = kwargs.get("prettify", True)
    if prettify:
        schema = json.dumps(json.loads(schema), indent=2)

    schema_name = kwargs.get("schema_name", True)

    with open(f"{output_directory}{PATH_SEP}{schema_name}.avsc", "w") as schema_file:
        schema_file.write(schema)


if __name__ == "__main__":
    pass
    #print(get_schema("com.gs.ftt.streaming.common.model.TransaccionAvro"))
    #print(topic_2_namespace("TP-CREDITO-TRANSFORMACION-ORIGINACION-UNICA-V1-PROSPECTOS-ADD"))

    #download_schemas(["TP-CREDITO-TRANSFORMACION-ORIGINACION-UNICA-V1-PROSPECTOS-ADD"], write_schema, output_directory="./schemas")
    #print(get_last_version("com.gs.credito.transformacion.originacion.unica.v1.model.prospectos.domicilios.add.ProspectosDomiciliosAdd"))

import chevron
from .constants import PATH_SEP
from .util import cammel_to_kebab
from .utils.templates_constants import TEMPLATE_README_PATH


def add_readme_bean(library_tmp_path, topic, schema):

    result = chevron.render(TEMPLATE_README_PATH, {
        "topic": topic,
        'beans': [
            {
                "bean_name": cammel_to_kebab(schema.split('.')[-1]),
            }
        ]
    })

    properties_file_name = 'readme.md'

    properties_output = library_tmp_path + PATH_SEP + properties_file_name

    with open(properties_output, 'a') as properties_file:
        properties_file.write(result)

def add_readme(unidad_negocio, dominio, library_tmp_path):

    result = chevron.render(TEMPLATE_README_PATH, {
        "title": f' ## library-{unidad_negocio}-{dominio}'
    })

    properties_file_name = 'readme.md'

    properties_output = library_tmp_path + PATH_SEP + properties_file_name

    with open(properties_output, 'a') as properties_file:
        properties_file.write(result)
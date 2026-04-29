from ..util import cammel_to_kebab
from ..utils import TemplateLoader
from ..utils.templates_constants import TEMPLATE_README_PATH


class BaseAdapter:

    def __init__(self, renderer: TemplateLoader):
        self.renderer = renderer


    def add_readme_bean(self, library_tmp_path, topic, schema):

        properties_file_name = 'readme.md'

        self.renderer.render_and_write(TEMPLATE_README_PATH, {
            "topic": topic,
            'beans': [
                {
                    "bean_name": cammel_to_kebab(schema.split('.')[-1]),
                }
            ]
        }, f'{library_tmp_path}/{properties_file_name}', write_mode='a')


    def add_readme(self, unidad_negocio, dominio, library_tmp_path):
        properties_file_name = 'readme.md'

        self.renderer.render_and_write(TEMPLATE_README_PATH, {
            "title": f' ## library-{unidad_negocio}-{dominio}'
        }, f'{library_tmp_path}/{properties_file_name}')

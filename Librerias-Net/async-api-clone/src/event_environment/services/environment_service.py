from ..commands import generate_event_environment_v2
from ...startup import app


def generate_environment(yaml_content,
                         create_topics,
                         default_curl_output = app.get_environment().get_property("folders.default_curl_output"),
                         **kwargs
                         ):

    generate_event_environment_v2(app, yaml_content, default_curl_output, no_topics=not create_topics, **kwargs)


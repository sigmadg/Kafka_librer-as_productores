class BaseClient:
    def get_last_version(self, subject):
        raise NotImplementedError

    def get_schema(self, subject):
        raise NotImplementedError


    def handle_schema(self, subject, handler, **kwargs):
        raise NotImplementedError

    def handle_topic_schemas(self, topics: list, handler, **kwargs):
        raise NotImplementedError


class AdapterRequest(object):
    def __init__(self, unit, domain, topics, offline, jdk, lang, spring, suffix, adapter_version, library_version):
        self.unit = unit
        self.domain = domain
        self.topics = topics
        self.offline = offline
        self.jdk = jdk
        self.lang = lang
        self.spring = spring
        self.suffix = suffix
        self.adapter_version = adapter_version
        self.library_version = library_version


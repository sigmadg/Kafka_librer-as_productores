from .main import producer_adapter_command, consumer_adapter_command
from .model import AdapterRequest


def producer(request: AdapterRequest):
      producer_adapter_command.build_producer_adapter(request.unit, request.domain, request.topics,
                                                    offline=request.offline, jdk=request.jdk, lang=request.lang,
                                                    spring=request.spring, suffix=request.suffix,
                                                    adapter_version=request.adapter_version,
                                                    library_version=request.library_version)


def consumer(request: AdapterRequest):
    consumer_adapter_command.build_consumer_adapter(request.unit, request.domain, request.topics,
                                                    offline=request.offline, jdk=request.jdk, lang=request.lang,
                                                    spring=request.spring, suffix=request.suffix,
                                                    adapter_version=request.adapter_version,
                                                    library_version=request.library_version)


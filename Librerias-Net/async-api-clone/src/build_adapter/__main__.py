from .main import producer_adapter_command, consumer_adapter_command
from .model import AdapterRequest


def producer(request: AdapterRequest):
      # Extraer topics y topics_data si están disponibles
      if isinstance(request.topics, dict) and 'topics' in request.topics:
          topics = request.topics['topics']
          topics_data = request.topics.get('topics_data')
      else:
          topics = request.topics
          topics_data = None
      
      producer_adapter_command.build_producer_adapter(request.unit, request.domain, topics,
                                                    offline=request.offline, jdk=request.jdk, lang=request.lang,
                                                    spring=request.spring, suffix=request.suffix,
                                                    adapter_version=request.adapter_version,
                                                    library_version=request.library_version,
                                                    topics_data=topics_data)


def consumer(request: AdapterRequest):
    # Extraer topics y topics_data si están disponibles
    if isinstance(request.topics, dict) and 'topics' in request.topics:
        topics = request.topics['topics']
        topics_data = request.topics.get('topics_data')
    else:
        topics = request.topics
        topics_data = None
    
    consumer_adapter_command.build_consumer_adapter(request.unit, request.domain, topics,
                                                    offline=request.offline, jdk=request.jdk, lang=request.lang,
                                                    spring=request.spring, suffix=request.suffix,
                                                    adapter_version=request.adapter_version,
                                                    library_version=request.library_version,
                                                    topics_data=topics_data)


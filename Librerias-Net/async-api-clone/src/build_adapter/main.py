from .commands import ConsumerAdapterCommand, ProducerAdapterCommand
from ..startup import app

consumer_adapter_command = ConsumerAdapterCommand(app)
producer_adapter_command = ProducerAdapterCommand(app)


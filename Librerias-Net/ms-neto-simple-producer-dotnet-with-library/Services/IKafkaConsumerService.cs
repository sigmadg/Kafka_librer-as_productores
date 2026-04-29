using ms_neto_simple_producer_dotnet.DTO;

namespace ms_neto_simple_producer_dotnet.Services;

public interface IKafkaConsumerService
{
    Task<ConsumerMessageDto?> ConsumeMessageAsync(string topic, int timeoutSeconds = 5);
    Task<List<ConsumerMessageDto>> ConsumeMessagesAsync(string topic, int maxMessages = 10, int timeoutSeconds = 10);
}


using Confluent.Kafka;
using Microsoft.Extensions.Configuration;
using ms_neto_simple_producer_dotnet.DTO;

namespace ms_neto_simple_producer_dotnet.Services;

public class KafkaConsumerService : IKafkaConsumerService, IDisposable
{
    private readonly ILogger<KafkaConsumerService> _logger;
    private readonly IConfiguration _configuration;
    private IConsumer<string, string>? _consumer;
    private readonly string _bootstrapServers;
    private readonly string _groupId;

    public KafkaConsumerService(
        ILogger<KafkaConsumerService> logger,
        IConfiguration configuration)
    {
        _logger = logger;
        _configuration = configuration;
        _bootstrapServers = _configuration["GlobalProducer:ProducerProperties:BootstrapServers:0"] ?? "localhost:9092";
        _groupId = $"http-consumer-{Guid.NewGuid():N}";
    }

    private IConsumer<string, string> GetConsumer()
    {
        if (_consumer != null)
        {
            return _consumer;
        }

        var config = new ConsumerConfig
        {
            BootstrapServers = _bootstrapServers,
            GroupId = _groupId,
            AutoOffsetReset = AutoOffsetReset.Earliest,
            EnableAutoCommit = true,
            EnablePartitionEof = true
        };

        _consumer = new ConsumerBuilder<string, string>(config)
            .SetErrorHandler((_, e) => _logger.LogError("Kafka Consumer Error: {Reason}", e.Reason))
            .Build();

        return _consumer;
    }

    public async Task<ConsumerMessageDto?> ConsumeMessageAsync(string topic, int timeoutSeconds = 5)
    {
        try
        {
            var consumer = GetConsumer();
            consumer.Subscribe(topic);

            var result = await Task.Run(() => consumer.Consume(TimeSpan.FromSeconds(timeoutSeconds)));

            if (result == null || result.IsPartitionEOF)
            {
                return null;
            }

            // Log received message details
            _logger.LogInformation("=== CONSUMER RECEIVED MESSAGE ===");
            _logger.LogInformation("Key: {Key}", result.Message.Key);
            _logger.LogInformation("Value Length: {Length} bytes", result.Message.Value?.Length ?? 0);
            _logger.LogInformation("Value (first 1000 chars): {Preview}", 
                result.Message.Value?.Length > 1000 ? result.Message.Value.Substring(0, 1000) + "..." : result.Message.Value ?? "");
            _logger.LogInformation("Complete Value: {CompleteValue}", result.Message.Value ?? "");
            _logger.LogInformation("Topic: {Topic}, Partition: {Partition}, Offset: {Offset}", 
                result.Topic, result.Partition, result.Offset);
            
            return new ConsumerMessageDto
            {
                Key = result.Message.Key,
                Value = result.Message.Value,
                Topic = result.Topic,
                Partition = result.Partition,
                Offset = result.Offset,
                Timestamp = result.Message.Timestamp.UtcDateTime
            };
        }
        catch (ConsumeException ex)
        {
            _logger.LogError(ex, "Error consuming message from topic {Topic}", topic);
            throw;
        }
    }

    public async Task<List<ConsumerMessageDto>> ConsumeMessagesAsync(string topic, int maxMessages = 10, int timeoutSeconds = 10)
    {
        var messages = new List<ConsumerMessageDto>();
        var startTime = DateTime.UtcNow;

        try
        {
            var consumer = GetConsumer();
            consumer.Subscribe(topic);

            while (messages.Count < maxMessages && (DateTime.UtcNow - startTime).TotalSeconds < timeoutSeconds)
            {
                try
                {
                    var result = await Task.Run(() => consumer.Consume(TimeSpan.FromSeconds(1)));

                    if (result == null)
                    {
                        continue;
                    }

                    if (result.IsPartitionEOF)
                    {
                        break;
                    }

                    // Log received message
                    _logger.LogInformation("Consumed message #{Count}: Key={Key}, ValueLength={Length}, Value={Value}", 
                        messages.Count + 1, result.Message.Key, result.Message.Value?.Length ?? 0, result.Message.Value ?? "");
                    
                    messages.Add(new ConsumerMessageDto
                    {
                        Key = result.Message.Key,
                        Value = result.Message.Value,
                        Topic = result.Topic,
                        Partition = result.Partition,
                        Offset = result.Offset,
                        Timestamp = result.Message.Timestamp.UtcDateTime
                    });
                }
                catch (ConsumeException ex)
                {
                    // Si es timeout, continuar (es esperado)
                    if (ex.Error.IsLocalError && ex.Error.Code.ToString().Contains("Timeout"))
                    {
                        continue;
                    }
                    _logger.LogWarning(ex, "Error consuming message: {Error}", ex.Error.Reason);
                }
            }
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error consuming messages from topic {Topic}", topic);
            throw;
        }

        return messages;
    }

    public void Dispose()
    {
        _consumer?.Dispose();
    }
}


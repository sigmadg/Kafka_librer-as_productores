using Confluent.Kafka;
using Microsoft.Extensions.Options;
using ms_neto_simple_producer_dotnet.DTO;
using System.Text.Json;

namespace ms_neto_simple_producer_dotnet.Services;

public class VentasAddService : IVentasAddService, IDisposable
{
    private readonly ILogger<VentasAddService> _logger;
    private readonly KafkaProducerConfig _config;
    private readonly IProducer<Null, string>? _producer;

    public VentasAddService(
        ILogger<VentasAddService> logger,
        IOptions<KafkaProducerConfig> config)
    {
        _logger = logger;
        _config = config.Value;

        if (!string.IsNullOrEmpty(_config.EnabledBeans) && 
            _config.EnabledBeans.Contains("ventas-add"))
        {
            var producerConfig = new ProducerConfig
            {
                BootstrapServers = _config.BootstrapServers
            };

            // Configure SSL if secure is enabled
            if (_config.Secure && _config.SecurityProtocol == "SSL")
            {
                producerConfig.SecurityProtocol = SecurityProtocol.Ssl;
                
                if (!string.IsNullOrEmpty(_config.SslTruststoreLocation))
                {
                    producerConfig.SslCaLocation = _config.SslTruststoreLocation;
                }
                
                if (!string.IsNullOrEmpty(_config.SslKeystoreLocation))
                {
                    producerConfig.SslCertificateLocation = _config.SslKeystoreLocation;
                }
            }

            _producer = new ProducerBuilder<Null, string>(producerConfig).Build();
            _logger.LogInformation("Kafka producer initialized for ventas-add");
        }
        else
        {
            _logger.LogWarning("Producer not available - ventas-add not enabled");
        }
    }

    public string VentasAdd(VentasAdd ventasAdd)
    {
        if (_producer != null)
        {
            try
            {
                var messageJson = JsonSerializer.Serialize(ventasAdd);
                var topic = !string.IsNullOrEmpty(_config.Topic) ? _config.Topic : "ventas-add";

                _producer.Produce(topic, new Message<Null, string> { Value = messageJson },
                    (deliveryReport) =>
                    {
                        if (deliveryReport.Error.Code != ErrorCode.NoError)
                        {
                            _logger.LogError($"Error sending message: {deliveryReport.Error.Reason}");
                        }
                        else
                        {
                            _logger.LogInformation($"Message sent to {deliveryReport.TopicPartitionOffset}");
                        }
                    });

                _producer.Flush(TimeSpan.FromSeconds(10));
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error sending message to Kafka");
            }
        }
        else
        {
            _logger.LogInformation("No producer available");
        }

        return Guid.NewGuid().ToString();
    }

    public void Dispose()
    {
        _producer?.Dispose();
    }
}


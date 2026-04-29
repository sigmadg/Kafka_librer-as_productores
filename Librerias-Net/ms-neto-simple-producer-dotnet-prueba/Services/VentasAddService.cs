using Confluent.Kafka;
using Microsoft.Extensions.Options;
using ms_neto_simple_producer_dotnet.DTO;
using System.Text.Json;
using System.Text.Json.Serialization;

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
            
            // Si el puerto es 9093 pero debería ser 9092 (Plaintext), ajustarlo
            if (producerConfig.BootstrapServers.Contains(":9093") && !_config.Secure)
            {
                producerConfig.BootstrapServers = producerConfig.BootstrapServers.Replace(":9093", ":9092");
                _logger.LogWarning("Ajustando BootstrapServers de 9093 a 9092 (Plaintext)");
            }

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
        _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
        _logger.LogInformation("🔧 VentasAddService.VentasAdd - INICIO");
        _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
        
        // Log del objeto recibido en el servicio
        _logger.LogInformation("📦 Objeto recibido en el servicio:");
        _logger.LogInformation("   ventasAdd es null: {IsNull}", ventasAdd == null);
        
        if (ventasAdd != null)
        {
            _logger.LogInformation("   Operation es null: {IsNull}", ventasAdd.Operation == null);
            _logger.LogInformation("   Transaction es null: {IsNull}", ventasAdd.Transaction == null);
            
            if (ventasAdd.Operation != null)
            {
                _logger.LogInformation("   ✅ Operation presente:");
                _logger.LogInformation("      - Messageid: '{MessageId}'", ventasAdd.Operation.Messageid ?? "NULL");
                _logger.LogInformation("      - Message: '{Message}'", ventasAdd.Operation.Message ?? "NULL");
                _logger.LogInformation("      - Timestamp: '{Timestamp}'", ventasAdd.Operation.Timestamp ?? "NULL");
            }
            else
            {
                _logger.LogWarning("   ⚠️  Operation es NULL");
            }
            
            if (ventasAdd.Transaction != null)
            {
                _logger.LogInformation("   ✅ Transaction presente:");
                _logger.LogInformation("      - Id: '{Id}'", ventasAdd.Transaction.Id ?? "NULL");
                _logger.LogInformation("      - Nombre: '{Nombre}'", ventasAdd.Transaction.Nombre ?? "NULL");
                _logger.LogInformation("      - Accion: '{Accion}'", ventasAdd.Transaction.Accion ?? "NULL");
                _logger.LogInformation("      - FechaHora: '{FechaHora}'", ventasAdd.Transaction.FechaHora ?? "NULL");
            }
            else
            {
                _logger.LogWarning("   ⚠️  Transaction es NULL");
            }
        }
        
        if (_producer != null)
        {
            try
            {
                // Serializar el mensaje a JSON con camelCase como en ComprasAddService
                var options = new JsonSerializerOptions
                {
                    PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
                    WriteIndented = false
                };
                var messageJson = JsonSerializer.Serialize(ventasAdd, options);
                
                _logger.LogInformation("📄 JSON Serializado (camelCase):");
                _logger.LogInformation("───────────────────────────────────────────────────────────────────────────────");
                _logger.LogInformation("{Message}", messageJson);
                _logger.LogInformation("───────────────────────────────────────────────────────────────────────────────");
                
                // Verificar si el JSON contiene los campos
                if (messageJson.Contains("\"operation\":null") || messageJson.Contains("\"operation\": null"))
                {
                    _logger.LogWarning("⚠️  El JSON serializado tiene 'operation' como null");
                }
                if (messageJson.Contains("\"transaction\":null") || messageJson.Contains("\"transaction\": null"))
                {
                    _logger.LogWarning("⚠️  El JSON serializado tiene 'transaction' como null");
                }
                
                // Detectar si el mensaje es de compras basándose en la estructura
                string topic = "ventas-add"; // Por defecto
                
                try
                {
                    var jsonDoc = JsonDocument.Parse(messageJson);
                    var root = jsonDoc.RootElement;
                    
                    // Verificar si es un mensaje de compras por el nombre de la transacción
                    if (root.TryGetProperty("transaction", out var transaccion))
                    {
                        if (transaccion.ValueKind == JsonValueKind.Object)
                        {
                            if (transaccion.TryGetProperty("nombre", out var nombre) && 
                                nombre.GetString()?.Contains("COMPRAS", StringComparison.OrdinalIgnoreCase) == true)
                            {
                                topic = "TP-SERGIO-PRUEBA-V1-COMPRAS-ADD";
                                _logger.LogInformation("Mensaje detectado como compras-add por nombre de transacción, usando tópico: {Topic}", topic);
                            }
                        }
                    }
                }
                catch (Exception parseEx)
                {
                    _logger.LogWarning(parseEx, "No se pudo analizar el JSON para detectar el tipo de mensaje, usando tópico por defecto");
                }
                
                // Si no se detectó como compras, usar el tópico configurado o el por defecto
                if (topic == "ventas-add")
                {
                    topic = !string.IsNullOrEmpty(_config.Topic) ? _config.Topic : "ventas-add";
                }

                _logger.LogInformation("Enviando mensaje a tópico: {Topic}", topic);

                _producer.Produce(topic, new Message<Null, string> { Value = messageJson },
                    (deliveryReport) =>
                    {
                        if (deliveryReport.Error.Code != ErrorCode.NoError)
                        {
                            _logger.LogError("❌ Error al enviar mensaje: {Reason} (Code: {Code})", 
                                deliveryReport.Error.Reason, deliveryReport.Error.Code);
                        }
                        else
                        {
                            _logger.LogInformation("✅ Mensaje enviado exitosamente a {TopicPartitionOffset}", 
                                deliveryReport.TopicPartitionOffset);
                        }
                    });

                _producer.Flush(TimeSpan.FromSeconds(10));
                _logger.LogInformation("✅ Mensaje enviado a Kafka exitosamente");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "❌ Error al enviar mensaje a Kafka");
                _logger.LogError("Stack trace: {StackTrace}", ex.StackTrace);
                throw;
            }
        }
        else
        {
            _logger.LogWarning("⚠️  Producer no disponible para ventas-add");
        }

        _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
        _logger.LogInformation("🔧 VentasAddService.VentasAdd - FIN");
        _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
        
        return Guid.NewGuid().ToString();
    }

    public void Dispose()
    {
        _producer?.Dispose();
    }
}


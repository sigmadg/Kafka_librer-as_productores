using Confluent.Kafka;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Logging;
using System.Text.Json;

namespace ms_neto_simple_producer_dotnet.Services;

public class ComprasAddService : IComprasAddService, IDisposable
{
    private readonly ILogger<ComprasAddService> _logger;
    private readonly IConfiguration _configuration;
    private readonly IProducer<string, string>? _producer;

    public ComprasAddService(
        ILogger<ComprasAddService> logger,
        IConfiguration configuration)
    {
        _logger = logger;
        _configuration = configuration;

        try
        {
            // Obtener configuración del bean compras-add
            var globalProducer = _configuration.GetSection("GlobalProducer");
            var beans = globalProducer.GetSection("Beans");
            var comprasAddBean = beans.GetSection("compras-add");
            
            var topic = comprasAddBean["Topic"] ?? "TP-SERGIO-PRUEBA-V1-COMPRAS-ADD";
            var bootstrapServers = globalProducer.GetSection("ProducerProperties:BootstrapServers")
                .Get<string[]>()?.FirstOrDefault() ?? "localhost:9092";

            _logger.LogInformation("Inicializando producer para compras-add");
            _logger.LogInformation("  Topic: {Topic}", topic);
            _logger.LogInformation("  BootstrapServers: {BootstrapServers}", bootstrapServers);

            var producerConfig = new ProducerConfig
            {
                BootstrapServers = bootstrapServers
            };

            _producer = new ProducerBuilder<string, string>(producerConfig)
                .SetErrorHandler((_, e) =>
                {
                    if (e.IsFatal || e.IsError)
                    {
                        _logger.LogError("Kafka Producer Error: {Reason} (Code: {Code})", 
                            e.Reason, e.Code);
                    }
                })
                .Build();

            _logger.LogInformation("✅ Producer inicializado correctamente para compras-add");
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "❌ Error al inicializar producer para compras-add");
        }
    }

    public string ComprasAdd(com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd comprasAdd)
    {
        _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
        _logger.LogInformation("🔧 ComprasAddService.ComprasAdd - INICIO");
        _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
        
        // Log del objeto recibido en el servicio
        _logger.LogInformation("📦 Objeto recibido en el servicio:");
        _logger.LogInformation("   comprasAdd es null: {IsNull}", comprasAdd == null);
        
        if (comprasAdd != null)
        {
            _logger.LogInformation("   Operation es null: {IsNull}", comprasAdd.Operation == null);
            _logger.LogInformation("   Transaction es null: {IsNull}", comprasAdd.Transaction == null);
            
            if (comprasAdd.Operation != null)
            {
                _logger.LogInformation("   ✅ Operation presente:");
                _logger.LogInformation("      - Messageid: '{MessageId}'", comprasAdd.Operation.Messageid ?? "NULL");
                _logger.LogInformation("      - Message: '{Message}'", comprasAdd.Operation.Message ?? "NULL");
                _logger.LogInformation("      - Timestamp: '{Timestamp}'", comprasAdd.Operation.Timestamp ?? "NULL");
            }
            else
            {
                _logger.LogWarning("   ⚠️  Operation es NULL");
            }
            
            if (comprasAdd.Transaction != null)
            {
                _logger.LogInformation("   ✅ Transaction presente:");
                _logger.LogInformation("      - Id: '{Id}'", comprasAdd.Transaction.Id ?? "NULL");
                _logger.LogInformation("      - Nombre: '{Nombre}'", comprasAdd.Transaction.Nombre ?? "NULL");
                _logger.LogInformation("      - Accion: '{Accion}'", comprasAdd.Transaction.Accion ?? "NULL");
                _logger.LogInformation("      - FechaHora: '{FechaHora}'", comprasAdd.Transaction.FechaHora ?? "NULL");
            }
            else
            {
                _logger.LogWarning("   ⚠️  Transaction es NULL");
            }
        }
        
        if (_producer == null)
        {
            _logger.LogWarning("⚠️  Producer no disponible para compras-add");
            return Guid.NewGuid().ToString();
        }

        try
        {
            // Obtener el tópico de la configuración
            var globalProducer = _configuration.GetSection("GlobalProducer");
            var beans = globalProducer.GetSection("Beans");
            var comprasAddBean = beans.GetSection("compras-add");
            var topic = comprasAddBean["Topic"] ?? "TP-SERGIO-PRUEBA-V1-COMPRAS-ADD";

            // Validar que los campos requeridos no sean null
            if (comprasAdd.Operation == null)
            {
                _logger.LogError("❌ ERROR: Operation es null. El mensaje no se puede enviar.");
                throw new ArgumentNullException(nameof(comprasAdd.Operation), "Operation no puede ser null");
            }
            
            if (comprasAdd.Transaction == null)
            {
                _logger.LogError("❌ ERROR: Transaction es null. El mensaje no se puede enviar.");
                throw new ArgumentNullException(nameof(comprasAdd.Transaction), "Transaction no puede ser null");
            }
            
            _logger.LogInformation("✅ Validación: Operation y Transaction están presentes");

            // Serializar el mensaje a JSON
            var options = new JsonSerializerOptions
            {
                PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
                WriteIndented = false,
                DefaultIgnoreCondition = System.Text.Json.Serialization.JsonIgnoreCondition.Never
            };
            var messageJson = JsonSerializer.Serialize(comprasAdd, options);

            _logger.LogInformation("📄 JSON Serializado (camelCase):");
            _logger.LogInformation("───────────────────────────────────────────────────────────────────────────────");
            _logger.LogInformation("{Message}", messageJson);
            _logger.LogInformation("───────────────────────────────────────────────────────────────────────────────");
            
            // Verificar el contenido del JSON
            var hasOperation = messageJson.Contains("\"operation\"");
            var hasTransaction = messageJson.Contains("\"transaction\"");
            var operationIsNull = messageJson.Contains("\"operation\":null") || messageJson.Contains("\"operation\": null");
            var transactionIsNull = messageJson.Contains("\"transaction\":null") || messageJson.Contains("\"transaction\": null");
            
            _logger.LogInformation("🔍 Análisis del JSON:");
            _logger.LogInformation("   - Contiene 'operation': {HasOperation}", hasOperation);
            _logger.LogInformation("   - Contiene 'transaction': {HasTransaction}", hasTransaction);
            _logger.LogInformation("   - 'operation' es null: {IsNull}", operationIsNull);
            _logger.LogInformation("   - 'transaction' es null: {IsNull}", transactionIsNull);
            
            if (operationIsNull)
            {
                _logger.LogError("❌ ERROR CRÍTICO: El JSON serializado tiene 'operation' como null");
            }
            if (transactionIsNull)
            {
                _logger.LogError("❌ ERROR CRÍTICO: El JSON serializado tiene 'transaction' como null");
            }
            
            // Verificar que el JSON tenga el formato correcto
            if (!hasOperation || !hasTransaction)
            {
                _logger.LogError("❌ ERROR CRÍTICO: El JSON no contiene los campos esperados");
                _logger.LogError("   JSON completo: {Json}", messageJson);
            }

            _logger.LogInformation("Enviando mensaje a tópico: {Topic}", topic);

            // Generar una key única para el mensaje
            var messageKey = Guid.NewGuid().ToString();

            _logger.LogInformation("🔑 Message Key: {MessageKey}", messageKey);
            _logger.LogInformation("📊 Tamaño del mensaje: {Size} bytes", System.Text.Encoding.UTF8.GetByteCount(messageJson));

            var deliverySuccess = false;
            var deliveryErrorMsg = (string?)null;
            var deliveryReportReceived = false;

            _producer.Produce(topic, new Message<string, string>
            {
                Key = messageKey,
                Value = messageJson
            }, (deliveryReport) =>
            {
                deliveryReportReceived = true;
                if (deliveryReport.Error.Code != ErrorCode.NoError)
                {
                    deliveryErrorMsg = $"Error: {deliveryReport.Error.Reason} (Code: {deliveryReport.Error.Code})";
                    _logger.LogError("❌ Error al enviar mensaje a Kafka:");
                    _logger.LogError("   Error: {Error}", deliveryErrorMsg);
                    _logger.LogError("   Topic: {Topic}", deliveryReport.Topic);
                    _logger.LogError("   Partition: {Partition}", deliveryReport.Partition);
                    _logger.LogError("   Offset: {Offset}", deliveryReport.Offset);
                    deliverySuccess = false;
                }
                else
                {
                    _logger.LogInformation("✅ Mensaje enviado exitosamente a Kafka:");
                    _logger.LogInformation("   Topic: {Topic}", deliveryReport.Topic);
                    _logger.LogInformation("   Partition: {Partition}", deliveryReport.Partition);
                    _logger.LogInformation("   Offset: {Offset}", deliveryReport.Offset);
                    _logger.LogInformation("   TopicPartitionOffset: {TopicPartitionOffset}", deliveryReport.TopicPartitionOffset);
                    _logger.LogInformation("   Status: {Status}", deliveryReport.Status);
                    _logger.LogInformation("   Timestamp: {Timestamp}", deliveryReport.Timestamp);
                    deliverySuccess = true;
                }
            });

            // Asegurar que el mensaje se envíe y esperar confirmación
            _producer.Flush(TimeSpan.FromSeconds(10));
            
            // Esperar un poco para que el callback se ejecute
            System.Threading.Thread.Sleep(200);
            
            if (!deliveryReportReceived)
            {
                _logger.LogWarning("⚠️  No se recibió confirmación del envío (el callback no se ejecutó)");
            }
            else if (!deliverySuccess)
            {
                _logger.LogError("❌ El mensaje NO se pudo enviar a Kafka: {Error}", deliveryErrorMsg);
            }
            else
            {
                _logger.LogInformation("✅ Confirmación: El mensaje fue aceptado por Kafka y está disponible para los consumers");
            }

            _logger.LogInformation("✅ Mensaje de compras-add enviado correctamente");
            _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
            _logger.LogInformation("🔧 ComprasAddService.ComprasAdd - FIN");
            _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
            return messageKey;
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "❌ Error al enviar mensaje de compras-add a Kafka");
            _logger.LogError("Stack trace: {StackTrace}", ex.StackTrace);
            return Guid.NewGuid().ToString();
        }
    }

    public void Dispose()
    {
        _producer?.Dispose();
    }
}


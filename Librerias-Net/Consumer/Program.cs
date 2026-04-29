using Confluent.Kafka;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Logging;

// Configurar logging
using var loggerFactory = LoggerFactory.Create(builder =>
{
    builder.AddConsole().SetMinimumLevel(LogLevel.Information);
});

var logger = loggerFactory.CreateLogger<Program>();

// Cargar configuración
var configuration = new ConfigurationBuilder()
    .SetBasePath(Directory.GetCurrentDirectory())
    .AddJsonFile("appsettings.json", optional: false, reloadOnChange: true)
    .Build();

// Obtener configuración de Kafka
var bootstrapServers = configuration["Kafka:BootstrapServers"] ?? "localhost:9092";
var topic = configuration["Kafka:Topic"] ?? "TP-SERGIO-PRUEBA-V1-COMPRAS-ADD";
var groupId = configuration["Kafka:GroupId"] ?? $"consumer-group-sergio-prueba-compras-add";
var autoOffsetReset = configuration["Kafka:AutoOffsetReset"] ?? "earliest";
var enableAutoCommit = bool.Parse(configuration["Kafka:EnableAutoCommit"] ?? "true");
var sessionTimeoutMs = int.Parse(configuration["Kafka:SessionTimeoutMs"] ?? "30000");
var heartbeatIntervalMs = int.Parse(configuration["Kafka:HeartbeatIntervalMs"] ?? "10000");
var securityProtocol = configuration["Kafka:SecurityProtocol"] ?? "Plaintext";

// Configuración SSL
var sslCaLocation = configuration["Kafka:Ssl:CaLocation"];
var sslCertificateLocation = configuration["Kafka:Ssl:CertificateLocation"];
var sslKeyLocation = configuration["Kafka:Ssl:KeyLocation"];
var sslKeyPassword = configuration["Kafka:Ssl:KeyPassword"];

// Configuración SASL
var saslMechanism = configuration["Kafka:Sasl:Mechanism"];
var saslUsername = configuration["Kafka:Sasl:Username"];
var saslPassword = configuration["Kafka:Sasl:Password"];

logger.LogInformation("==========================================");
logger.LogInformation("Kafka Consumer - TP-SERGIO-PRUEBA-V1-COMPRAS-ADD");
logger.LogInformation("==========================================");
logger.LogInformation("Bootstrap Servers: {BootstrapServers}", bootstrapServers);
logger.LogInformation("Topic: {Topic}", topic);
logger.LogInformation("Group ID: {GroupId}", groupId);
logger.LogInformation("Auto Offset Reset: {AutoOffsetReset}", autoOffsetReset);
logger.LogInformation("Security Protocol: {SecurityProtocol}", securityProtocol);
logger.LogInformation("==========================================");
logger.LogInformation("Presiona Ctrl+C para detener el consumer");
logger.LogInformation("==========================================");
logger.LogInformation("");

// Omitir verificación previa - ir directo al consumer
logger.LogInformation("🔍 Iniciando consumer directamente...");
logger.LogInformation("");

// Configurar el consumer con configuración mínima y explícita
var config = new ConsumerConfig
{
    BootstrapServers = bootstrapServers,
    GroupId = groupId,
    AutoOffsetReset = Enum.Parse<AutoOffsetReset>(autoOffsetReset, ignoreCase: true),
    EnableAutoCommit = enableAutoCommit,
    EnablePartitionEof = true,
    // Configuración para evitar problemas de ApiVersion
    SocketTimeoutMs = 60000,
    MetadataMaxAgeMs = 300000,
    // Forzar protocolo explícitamente
    SecurityProtocol = SecurityProtocol.Plaintext
};

// Configurar Security Protocol solo si no es Plaintext (ya lo configuramos arriba)
if (securityProtocol != null && !securityProtocol.Equals("Plaintext", StringComparison.OrdinalIgnoreCase))
{
    if (Enum.TryParse<SecurityProtocol>(securityProtocol, ignoreCase: true, out var securityProtocolEnum))
    {
        config.SecurityProtocol = securityProtocolEnum;
    }
}

// Configurar SSL si está habilitado
if (config.SecurityProtocol == SecurityProtocol.Ssl || config.SecurityProtocol == SecurityProtocol.SaslSsl)
{
    if (!string.IsNullOrEmpty(sslCaLocation))
        config.SslCaLocation = sslCaLocation;
    if (!string.IsNullOrEmpty(sslCertificateLocation))
        config.SslCertificateLocation = sslCertificateLocation;
    if (!string.IsNullOrEmpty(sslKeyLocation))
        config.SslKeyLocation = sslKeyLocation;
    if (!string.IsNullOrEmpty(sslKeyPassword))
        config.SslKeyPassword = sslKeyPassword;
}

// Configurar SASL si está habilitado
if (config.SecurityProtocol == SecurityProtocol.SaslPlaintext || config.SecurityProtocol == SecurityProtocol.SaslSsl)
{
    if (!string.IsNullOrEmpty(saslMechanism))
        config.SaslMechanism = Enum.TryParse<SaslMechanism>(saslMechanism, ignoreCase: true, out var sm) ? sm : SaslMechanism.Plain;
    if (!string.IsNullOrEmpty(saslUsername))
        config.SaslUsername = saslUsername;
    if (!string.IsNullOrEmpty(saslPassword))
        config.SaslPassword = saslPassword;
}

// Variables para controlar la frecuencia de mensajes de error
DateTime? lastTransportError = null;
bool allBrokersDownShown = false;

try
{
    using var consumer = new ConsumerBuilder<string, string>(config)
        .SetErrorHandler((_, e) => 
        {
            // Filtrar errores comunes que no necesitan ser mostrados repetidamente
            // Solo mostrar errores de transporte una vez cada cierto tiempo
            if (e.Code == ErrorCode.Local_Transport && e.Reason.Contains("Disconnected"))
            {
                var now = DateTime.UtcNow;
                if (lastTransportError.HasValue && (now - lastTransportError.Value).TotalSeconds < 10)
                {
                    return; // Suprimir errores repetitivos
                }
                lastTransportError = now;
            }
            
            if (e.IsFatal || e.IsError)
            {
                // No mostrar errores de "AllBrokersDown" repetidamente si ya se mostró el mensaje inicial
                if (e.Code == ErrorCode.Local_AllBrokersDown)
                {
                    if (allBrokersDownShown) return;
                    allBrokersDownShown = true;
                }
                
                logger.LogError("❌ Kafka Error: {Reason} (Code: {Code}, IsFatal: {IsFatal}, IsError: {IsError})", 
                    e.Reason, e.Code, e.IsFatal, e.IsError);
                
                // Mensajes de ayuda para errores comunes
                if (e.Reason.Contains("Disconnected") && e.Reason.Contains("ApiVersion"))
                {
                    logger.LogError("");
                    logger.LogError("💡 Este error generalmente indica:");
                    logger.LogError("   - El broker de Kafka no está ejecutándose en {BootstrapServers}", bootstrapServers);
                    logger.LogError("   - Configuración incorrecta de SecurityProtocol (ej: usando SSL cuando debería ser Plaintext)");
                    logger.LogError("   - El broker está en una dirección/puerto diferente");
                    logger.LogError("   - El listener del broker está configurado para otra dirección (ej: 127.0.0.1 vs localhost)");
                    logger.LogError("");
                    logger.LogError("   💡 Intenta cambiar 'localhost' por '127.0.0.1' o viceversa en appsettings.json");
                    logger.LogError("");
                }
            }
            else
            {
                logger.LogWarning("⚠️ Kafka Warning: {Reason} (Code: {Code})", e.Reason, e.Code);
            }
        })
        .SetLogHandler((_, m) => 
        {
            if (m.Level >= SyslogLevel.Warning)
            {
                logger.LogWarning("Kafka Log: {Message}", m.Message);
            }
        })
        .Build();

    consumer.Subscribe(topic);

    logger.LogInformation("✅ Suscrito al tópico: {Topic}", topic);
    logger.LogInformation("⏳ Esperando mensajes...");
    logger.LogInformation("📋 Configuración del consumer:");
    logger.LogInformation("   - GroupId: {GroupId}", groupId);
    logger.LogInformation("   - AutoOffsetReset: {AutoOffsetReset}", autoOffsetReset);
    logger.LogInformation("   - BootstrapServers: {BootstrapServers}", bootstrapServers);
    logger.LogInformation("");
    
    // Esperar un poco para la asignación de particiones
    logger.LogInformation("⏳ Esperando asignación de particiones...");
    var maxWaitTime = TimeSpan.FromSeconds(10);
    var startTime = DateTime.UtcNow;
    var assignment = consumer.Assignment;
    
    while ((assignment == null || assignment.Count == 0) && (DateTime.UtcNow - startTime) < maxWaitTime)
    {
        Thread.Sleep(500);
        assignment = consumer.Assignment;
    }
    
    // Log de particiones asignadas
    if (assignment != null && assignment.Count > 0)
    {
        logger.LogInformation("✅ Partitions asignadas: {Partitions}", string.Join(", ", assignment.Select(p => $"{p.Topic}[{p.Partition}]")));
        foreach (var partition in assignment)
        {
            try
            {
                var watermark = consumer.QueryWatermarkOffsets(partition, TimeSpan.FromSeconds(5));
                logger.LogInformation("   Partition {Partition}: Low={Low}, High={High} (Total messages: {Total})", 
                    partition.Partition, watermark.Low, watermark.High, watermark.High - watermark.Low);
            }
            catch (Exception ex)
            {
                logger.LogWarning(ex, "   ⚠️ No se pudo obtener información de la partition {Partition}", partition.Partition);
            }
        }
    }
    else
    {
        logger.LogWarning("⚠️ No hay partitions asignadas todavía.");
        logger.LogWarning("   Esto puede indicar que:");
        logger.LogWarning("   - El tópico '{Topic}' no existe", topic);
        logger.LogWarning("   - No hay conexión con el broker");
        logger.LogWarning("   - El consumer aún está en proceso de asignación");
        logger.LogWarning("");
        logger.LogWarning("   Continuando... el consumer intentará conectarse automáticamente.");
    }
    logger.LogInformation("");

    var messageCount = 0;
    var cancellationTokenSource = new CancellationTokenSource();

    // Manejar Ctrl+C
    Console.CancelKeyPress += (_, e) =>
    {
        e.Cancel = true;
        cancellationTokenSource.Cancel();
        logger.LogInformation("");
        logger.LogInformation("🛑 Deteniendo consumer...");
    };

    try
    {
        while (!cancellationTokenSource.Token.IsCancellationRequested)
        {
            try
            {
                var result = consumer.Consume(TimeSpan.FromSeconds(1));

                if (result == null)
                {
                    continue;
                }

                if (result.IsPartitionEOF)
                {
                    logger.LogDebug("Llegó al final de la partición {Partition}, offset: {Offset}",
                        result.Partition, result.Offset);
                    continue;
                }

                messageCount++;
                var timestamp = result.Message.Timestamp.UtcDateTime;
                
                // Log del mensaje recibido
                logger.LogInformation("=== MENSAJE RECIBIDO ===");
                logger.LogInformation("Key: {Key}", result.Message.Key ?? "(null)");
                logger.LogInformation("Topic: {Topic}, Partition: {Partition}, Offset: {Offset}", 
                    result.Topic, result.Partition, result.Offset);
                logger.LogInformation("Raw Value Length: {Length} bytes", result.Message.Value?.Length ?? 0);
                
                var rawValue = result.Message.Value ?? "";
                
                // Intentar formatear el JSON si es posible
                string formattedValue = rawValue;
                try
                {
                    var jsonDoc = System.Text.Json.JsonDocument.Parse(formattedValue);
                    formattedValue = UnescapeNestedJsonStrings(jsonDoc);
                    logger.LogInformation("✅ Mensaje es JSON válido");
                }
                catch (Exception jsonEx)
                {
                    logger.LogWarning(jsonEx, "⚠️ El mensaje no es JSON válido. Usando valor original.");
                }

                // Formatear salida visual mejorada
                Console.ForegroundColor = ConsoleColor.Cyan;
                Console.WriteLine("\n╔═══════════════════════════════════════════════════════════════════════════════╗");
                Console.WriteLine($"║  📨 MENSAJE #{messageCount} RECIBIDO - TP-SERGIO-PRUEBA-V1-COMPRAS-ADD        ║");
                Console.WriteLine("╠═══════════════════════════════════════════════════════════════════════════════╣");
                Console.ResetColor();
                
                Console.ForegroundColor = ConsoleColor.Yellow;
                Console.WriteLine($"  🔑 Key:           {result.Message.Key ?? "(null)"}");
                Console.WriteLine($"  📦 Topic:         {result.Topic}");
                Console.WriteLine($"  📍 Partition:     {result.Partition}");
                Console.WriteLine($"  📊 Offset:        {result.Offset}");
                Console.WriteLine($"  🕐 Timestamp:      {timestamp:yyyy-MM-dd HH:mm:ss.fff} UTC");
                Console.ResetColor();
                
                Console.ForegroundColor = ConsoleColor.Green;
                Console.WriteLine("\n  📄 Contenido del Mensaje:");
                Console.ResetColor();
                Console.WriteLine("  ───────────────────────────────────────────────────────────────────────────────");
                
                // Mostrar el JSON formateado con indentación
                var lines = formattedValue.Split('\n');
                foreach (var line in lines)
                {
                    Console.WriteLine($"  {line}");
                }
                
                Console.ForegroundColor = ConsoleColor.Cyan;
                Console.WriteLine("╚═══════════════════════════════════════════════════════════════════════════════╝\n");
                Console.ResetColor();
                
                logger.LogInformation("Mensaje #{MessageCount} recibido - Key: {Key}, Offset: {Offset}", 
                    messageCount, result.Message.Key ?? "(null)", result.Offset);
            }
            catch (ConsumeException e)
            {
                // Si es un timeout, no es un error - solo continuar
                if (e.Error.IsLocalError && e.Error.Code.ToString().Contains("Timeout"))
                {
                    continue;
                }
                
                // Manejar el caso cuando el tópico no existe
                if (e.Error.Code == ErrorCode.UnknownTopicOrPart)
                {
                    logger.LogWarning("⚠️ El tópico '{Topic}' no existe todavía.", topic);
                    logger.LogInformation("💡 Crea el tópico con:");
                    logger.LogInformation("   kafka-topics.sh --create --bootstrap-server {BootstrapServers} --topic {Topic} --partitions 1 --replication-factor 1", 
                        bootstrapServers, topic);
                    logger.LogInformation("⏳ Esperando 5 segundos antes de reintentar...");
                    Thread.Sleep(5000);
                    continue;
                }
                
                logger.LogError(e, "❌ Error al consumir mensaje: {Error} (Code: {Code})", 
                    e.Error.Reason, e.Error.Code);
                
                if (e.Error.IsBrokerError || e.Error.IsLocalError)
                {
                    logger.LogWarning("⏳ Esperando 2 segundos antes de reintentar...");
                    Thread.Sleep(2000);
                }
                else
                {
                    Thread.Sleep(1000);
                }
            }
            catch (KafkaException e)
            {
                logger.LogError(e, "❌ Error de Kafka: {Error}", e.Message);
                logger.LogWarning("⏳ Esperando 2 segundos antes de reintentar...");
                Thread.Sleep(2000);
            }
            catch (Exception e)
            {
                logger.LogError(e, "❌ Error inesperado: {Error}", e.Message);
                logger.LogWarning("⏳ Esperando 2 segundos antes de reintentar...");
                Thread.Sleep(2000);
            }
        }
    }
    catch (OperationCanceledException)
    {
        logger.LogInformation("Consumer cancelado");
    }

    logger.LogInformation("");
    logger.LogInformation("==========================================");
    logger.LogInformation("📊 Resumen");
    logger.LogInformation("==========================================");
    logger.LogInformation("Total de mensajes recibidos: {MessageCount}", messageCount);
    logger.LogInformation("==========================================");
}
catch (Exception ex)
{
    logger.LogError(ex, "Error fatal en el consumer");
    Environment.Exit(1);
}

/// <summary>
/// Unescapes nested JSON strings in the JSON document (e.g., operation.message)
/// </summary>
static string UnescapeNestedJsonStrings(System.Text.Json.JsonDocument doc)
{
    using var stream = new System.IO.MemoryStream();
    using var writer = new System.Text.Json.Utf8JsonWriter(stream, new System.Text.Json.JsonWriterOptions 
    { 
        Indented = true 
    });
    
    UnescapeJsonElement(writer, doc.RootElement);
    writer.Flush();
    
    return System.Text.Encoding.UTF8.GetString(stream.ToArray());
}

static void UnescapeJsonElement(System.Text.Json.Utf8JsonWriter writer, System.Text.Json.JsonElement element)
{
    switch (element.ValueKind)
    {
        case System.Text.Json.JsonValueKind.Object:
            writer.WriteStartObject();
            foreach (var prop in element.EnumerateObject())
            {
                writer.WritePropertyName(prop.Name);
                
                // If the property is "message" and it's a string that looks like JSON, try to parse and unescape it
                if (prop.Name.Equals("message", StringComparison.OrdinalIgnoreCase) && 
                    prop.Value.ValueKind == System.Text.Json.JsonValueKind.String)
                {
                    var messageValue = prop.Value.GetString();
                    if (!string.IsNullOrEmpty(messageValue) && 
                        (messageValue.TrimStart().StartsWith("{") || messageValue.TrimStart().StartsWith("[")))
                    {
                        try
                        {
                            // Try to parse the nested JSON
                            var nestedDoc = System.Text.Json.JsonDocument.Parse(messageValue);
                            UnescapeJsonElement(writer, nestedDoc.RootElement);
                        }
                        catch
                        {
                            // If parsing fails, write as string
                            writer.WriteStringValue(messageValue);
                        }
                    }
                    else
                    {
                        writer.WriteStringValue(messageValue);
                    }
                }
                else
                {
                    UnescapeJsonElement(writer, prop.Value);
                }
            }
            writer.WriteEndObject();
            break;
            
        case System.Text.Json.JsonValueKind.Array:
            writer.WriteStartArray();
            foreach (var item in element.EnumerateArray())
            {
                UnescapeJsonElement(writer, item);
            }
            writer.WriteEndArray();
            break;
            
        case System.Text.Json.JsonValueKind.String:
            writer.WriteStringValue(element.GetString());
            break;
            
        case System.Text.Json.JsonValueKind.Number:
            if (element.TryGetInt64(out var intValue))
                writer.WriteNumberValue(intValue);
            else
                writer.WriteNumberValue(element.GetDouble());
            break;
            
        case System.Text.Json.JsonValueKind.True:
            writer.WriteBooleanValue(true);
            break;
            
        case System.Text.Json.JsonValueKind.False:
            writer.WriteBooleanValue(false);
            break;
            
        case System.Text.Json.JsonValueKind.Null:
            writer.WriteNullValue();
            break;
            
        default:
            writer.WriteStringValue(element.GetRawText());
            break;
    }
}


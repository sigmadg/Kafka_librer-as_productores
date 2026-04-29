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
// Primero intentar desde el directorio del consumer, luego desde el directorio padre
var currentDir = Directory.GetCurrentDirectory();
var consumerAppSettings = Path.Combine(currentDir, "appsettings.json");
var parentDir = Directory.GetParent(currentDir)?.FullName ?? "";
var parentAppSettings = Path.Combine(parentDir, "appsettings.json");

var configurationBuilder = new ConfigurationBuilder()
    .SetBasePath(currentDir);

// Cargar appsettings.json del consumer si existe
if (File.Exists(consumerAppSettings))
{
    configurationBuilder.AddJsonFile("appsettings.json", optional: false, reloadOnChange: true);
}

// Cargar appsettings.json del proyecto principal si existe
if (File.Exists(parentAppSettings))
{
    configurationBuilder.AddJsonFile(parentAppSettings, optional: true, reloadOnChange: true);
}

var configuration = configurationBuilder.Build();

// Obtener configuración de Kafka
var bootstrapServers = configuration["Kafka:BootstrapServers"] 
    ?? configuration["GlobalProducer:ProducerProperties:BootstrapServers:0"] 
    ?? "localhost:9092";

// Obtener el tópico del primer bean configurado en GlobalProducer:Beans
var topic = configuration["Kafka:Topic"];
if (string.IsNullOrWhiteSpace(topic))
{
    // Buscar el primer bean en GlobalProducer:Beans
    var beansSection = configuration.GetSection("GlobalProducer:Beans");
    if (beansSection.Exists())
    {
        var firstBean = beansSection.GetChildren().FirstOrDefault();
        if (firstBean != null)
        {
            topic = firstBean["Topic"];
        }
    }
}

// Fallback al tópico por defecto si no se encuentra
topic ??= "TP-DEMO-TEST-V1-DEMO-ADD";

// Use a unique group ID to always read from the beginning (for testing)
var groupId = configuration["Kafka:GroupId"] ?? $"test-consumer-group-{Guid.NewGuid():N}";
var autoOffsetReset = configuration["Kafka:AutoOffsetReset"] ?? "earliest";

logger.LogInformation("==========================================");
logger.LogInformation("Kafka Consumer - Iniciando");
logger.LogInformation("==========================================");
logger.LogInformation("Bootstrap Servers: {BootstrapServers}", bootstrapServers);
logger.LogInformation("Topic: {Topic}", topic);
logger.LogInformation("Group ID: {GroupId}", groupId);
logger.LogInformation("Auto Offset Reset: {AutoOffsetReset}", autoOffsetReset);
logger.LogInformation("==========================================");
logger.LogInformation("Presiona Ctrl+C para detener el consumer");
logger.LogInformation("==========================================");
logger.LogInformation("");

// Configurar el consumer
var config = new ConsumerConfig
{
    BootstrapServers = bootstrapServers,
    GroupId = groupId,
    AutoOffsetReset = Enum.Parse<AutoOffsetReset>(autoOffsetReset, ignoreCase: true),
    EnableAutoCommit = true,
    EnablePartitionEof = true,
    // Add more configuration for better message consumption
    FetchMinBytes = 1,
    FetchWaitMaxMs = 1000,
    SessionTimeoutMs = 30000,
    HeartbeatIntervalMs = 10000
};

logger.LogInformation("Consumer Config - GroupId: {GroupId}, AutoOffsetReset: {AutoOffsetReset}", groupId, autoOffsetReset);

try
{
    using var consumer = new ConsumerBuilder<string, string>(config)
        .SetErrorHandler((_, e) => 
        {
            // Solo loggear errores que no sean informativos
            if (e.IsFatal || e.IsError)
            {
                logger.LogError("❌ Kafka Error: {Reason} (Code: {Code}, IsFatal: {IsFatal}, IsError: {IsError})", 
                    e.Reason, e.Code, e.IsFatal, e.IsError);
            }
            else
            {
                logger.LogWarning("⚠️ Kafka Warning: {Reason} (Code: {Code})", e.Reason, e.Code);
            }
        })
        .SetLogHandler((_, m) => 
        {
            // Solo loggear mensajes de nivel Warning o superior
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
    
    // Wait a bit for partition assignment
    Thread.Sleep(2000);
    
    // Log assigned partitions
    var assignment = consumer.Assignment;
    if (assignment != null && assignment.Count > 0)
    {
        logger.LogInformation("✅ Partitions asignadas: {Partitions}", string.Join(", ", assignment.Select(p => $"{p.Topic}[{p.Partition}]")));
        foreach (var partition in assignment)
        {
            var watermark = consumer.QueryWatermarkOffsets(partition, TimeSpan.FromSeconds(5));
            logger.LogInformation("   Partition {Partition}: Low={Low}, High={High} (Total messages: {Total})", 
                partition.Partition, watermark.Low, watermark.High, watermark.High - watermark.Low);
        }
    }
    else
    {
        logger.LogWarning("⚠️ No hay partitions asignadas todavía. Esperando asignación...");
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
                
                // Log raw message details
                logger.LogInformation("=== MENSAJE RECIBIDO ===");
                logger.LogInformation("Key: {Key}", result.Message.Key ?? "(null)");
                logger.LogInformation("Topic: {Topic}, Partition: {Partition}, Offset: {Offset}", 
                    result.Topic, result.Partition, result.Offset);
                logger.LogInformation("Raw Value Length: {Length} bytes", result.Message.Value?.Length ?? 0);
                
                // Get the complete raw value
                var rawValue = result.Message.Value ?? "";
                logger.LogInformation("Raw Value (complete): {RawValue}", rawValue);
                logger.LogInformation("Raw Value (hex, first 200 bytes): {Hex}", 
                    rawValue.Length > 0 ? BitConverter.ToString(System.Text.Encoding.UTF8.GetBytes(rawValue.Substring(0, Math.Min(200, rawValue.Length)))).Replace("-", " ") : "");
                
                // Intentar formatear el JSON si es posible
                string formattedValue = rawValue;
                try
                {
                    var jsonDoc = System.Text.Json.JsonDocument.Parse(formattedValue);
                    
                    // Try to unescape and format nested JSON strings (like in operation.message)
                    formattedValue = UnescapeNestedJsonStrings(jsonDoc);
                    
                    logger.LogInformation("✅ Mensaje es JSON válido. Longitud formateada: {Length} caracteres", formattedValue.Length);
                    logger.LogInformation("JSON formateado completo: {FormattedJson}", formattedValue);
                }
                catch (Exception jsonEx)
                {
                    logger.LogWarning(jsonEx, "⚠️ El mensaje no es JSON válido. Usando valor original. Error: {Error}", jsonEx.Message);
                    logger.LogInformation("Valor original completo (length: {Length}): {Value}", rawValue.Length, rawValue);
                    
                    // Try to decode as UTF-8 bytes
                    try
                    {
                        var bytes = System.Text.Encoding.UTF8.GetBytes(rawValue);
                        logger.LogInformation("Valor como bytes UTF-8 (length: {Length}): {Bytes}", 
                            bytes.Length, BitConverter.ToString(bytes).Replace("-", " "));
                    }
                    catch { }
                }

                // Formatear salida visual mejorada
                Console.ForegroundColor = ConsoleColor.Cyan;
                Console.WriteLine("\n╔═══════════════════════════════════════════════════════════════════════════════╗");
                Console.WriteLine($"║  📨 MENSAJE #{messageCount} RECIBIDO DEL PRODUCER                              ║");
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
                
                // También loggear para compatibilidad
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
                
                logger.LogError(e, "❌ Error al consumir mensaje: {Error} (Code: {Code})", 
                    e.Error.Reason, e.Error.Code);
                
                // Si es un error de broker o de red, esperar más tiempo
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


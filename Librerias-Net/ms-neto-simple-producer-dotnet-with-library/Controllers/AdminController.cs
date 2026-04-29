using Microsoft.AspNetCore.Mvc;
using Microsoft.Extensions.Configuration;
using ms_neto_simple_producer_dotnet.DTO;
using ms_neto_simple_producer_dotnet.Services;
using System.Text.Json;

namespace ms_neto_simple_producer_dotnet.Controllers;

[ApiController]
[Route("api/[controller]")]
public class AdminController : ControllerBase
{
    private readonly IProducerService _producerService;
    private readonly IKafkaConsumerService _kafkaConsumerService;
    private readonly ILogger<AdminController> _logger;
    private readonly IConfiguration _configuration;

    public AdminController(
        IProducerService producerService,
        IKafkaConsumerService kafkaConsumerService,
        ILogger<AdminController> logger,
        IConfiguration configuration)
    {
        _producerService = producerService;
        _kafkaConsumerService = kafkaConsumerService;
        _logger = logger;
        _configuration = configuration;
    }

    /// <summary>
    /// Sends a message to Kafka using the secure producer library
    /// Bean name is determined from asyncApiData.topicos.nombre and asyncApiData.topicos.accion
    /// (e.g., nombre="COMPRAS" + accion="add" = bean name "compras-add")
    /// </summary>
    /// <param name="ventasAdd">The message data</param>
    /// <param name="beanName">Optional bean name. If not provided, uses the first configured bean.</param>
    /// <returns>Result with folio and message</returns>
    [HttpPost("send")]
    public IActionResult SendMessage([FromBody] VentasAdd ventasAdd, [FromQuery] string? beanName = null)
    {
        try
        {
            if (ventasAdd == null)
            {
                return BadRequest(new ResultadoDto(string.Empty, "Request body cannot be null"));
            }

            var folio = _producerService.SendMessage(ventasAdd, beanName);
            var resultado = new ResultadoDto(folio, "Operacion Exitosa.");
            return Ok(resultado);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error processing send message request");
            return StatusCode(500, new ResultadoDto(string.Empty, $"Error: {ex.Message}"));
        }
    }

    /// <summary>
    /// Sends a compras-add message to Kafka using the secure producer library
    /// Uses the default bean configured in appsettings.json
    /// </summary>
    /// <param name="ventasAdd">The compras-add data</param>
    /// <returns>Result with folio and message</returns>
    [HttpPost("compras-add")]
    public IActionResult ComprasAdd([FromBody] VentasAdd ventasAdd)
    {
        _logger.LogInformation("Received compras-add request with data: {Data}", 
            System.Text.Json.JsonSerializer.Serialize(ventasAdd, new System.Text.Json.JsonSerializerOptions { WriteIndented = true }));
        return SendMessage(ventasAdd, null);
    }

    /// <summary>
    /// Consumes a single message from Kafka topic
    /// </summary>
    /// <param name="topic">Topic name (default: first topic from GlobalProducer:Beans)</param>
    /// <param name="timeout">Timeout in seconds (default: 5)</param>
    /// <returns>Consumed message or null if no message available</returns>
    [HttpGet("consume")]
    public async Task<IActionResult> ConsumeMessage(
        [FromQuery] string? topic = null,
        [FromQuery] int timeout = 5)
    {
        try
        {
            // Get default topic from first bean if not provided
            var topicName = topic;
            if (string.IsNullOrWhiteSpace(topicName))
            {
                var firstBeanName = ProducerConfigurationHelper.GetFirstBeanName(_configuration);
                if (firstBeanName != null)
                {
                    topicName = ProducerConfigurationHelper.GetBeanTopic(_configuration, firstBeanName);
                }
            }
            
            // Fallback to a default if still null
            topicName ??= "TP-DEMO-TEST-V1-DEMO-ADD";
            var message = await _kafkaConsumerService.ConsumeMessageAsync(topicName, timeout);

            if (message == null)
            {
                return NotFound(new { mensaje = $"No hay mensajes disponibles en el tópico '{topicName}' dentro del timeout de {timeout} segundos" });
            }

            // Formatear el valor como JSON si es posible
            string formattedValue = message.Value ?? "";
            try
            {
                var jsonDoc = System.Text.Json.JsonDocument.Parse(formattedValue);
                formattedValue = System.Text.Json.JsonSerializer.Serialize(jsonDoc, new System.Text.Json.JsonSerializerOptions 
                { 
                    WriteIndented = true 
                });
            }
            catch
            {
                // Si no es JSON válido, usar el valor original
            }

            return Ok(new
            {
                mensaje = $"Mensaje #{message.Offset + 1} recibido del producer",
                metadata = new
                {
                    key = message.Key,
                    topic = message.Topic,
                    partition = message.Partition,
                    offset = message.Offset,
                    timestamp = message.Timestamp
                },
                contenido = new
                {
                    raw = message.Value,
                    formatted = formattedValue
                }
            });
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error consuming message from Kafka");
            return StatusCode(500, new { error = $"Error: {ex.Message}" });
        }
    }

    /// <summary>
    /// Consumes multiple messages from Kafka topic
    /// </summary>
    /// <param name="topic">Topic name (default: first topic from GlobalProducer:Beans)</param>
    /// <param name="maxMessages">Maximum number of messages to consume (default: 10)</param>
    /// <param name="timeout">Timeout in seconds (default: 10)</param>
    /// <returns>List of consumed messages</returns>
    [HttpGet("consume-multiple")]
    public async Task<IActionResult> ConsumeMessages(
        [FromQuery] string? topic = null,
        [FromQuery] int maxMessages = 10,
        [FromQuery] int timeout = 10)
    {
        try
        {
            // Get default topic from first bean if not provided
            var topicName = topic;
            if (string.IsNullOrWhiteSpace(topicName))
            {
                var firstBeanName = ProducerConfigurationHelper.GetFirstBeanName(_configuration);
                if (firstBeanName != null)
                {
                    topicName = ProducerConfigurationHelper.GetBeanTopic(_configuration, firstBeanName);
                }
            }
            
            // Fallback to a default if still null
            topicName ??= "TP-DEMO-TEST-V1-DEMO-ADD";
            var messages = await _kafkaConsumerService.ConsumeMessagesAsync(topicName, maxMessages, timeout);

            // Formatear cada mensaje
            var formattedMessages = messages.Select((msg, index) => new
            {
                numero = index + 1,
                metadata = new
                {
                    key = msg.Key,
                    topic = msg.Topic,
                    partition = msg.Partition,
                    offset = msg.Offset,
                    timestamp = msg.Timestamp
                },
                contenido = new
                {
                    raw = msg.Value,
                    formatted = TryFormatJson(msg.Value ?? "")
                }
            }).ToList();

            return Ok(new
            {
                resumen = new
                {
                    topic = topicName,
                    totalMensajes = messages.Count,
                    timestamp = DateTime.UtcNow
                },
                mensajes = formattedMessages
            });
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error consuming messages from Kafka");
            return StatusCode(500, new { error = $"Error: {ex.Message}" });
        }
    }

    private string TryFormatJson(string jsonString)
    {
        if (string.IsNullOrWhiteSpace(jsonString))
            return jsonString;

        try
        {
            var jsonDoc = JsonDocument.Parse(jsonString);
            return JsonSerializer.Serialize(jsonDoc, new JsonSerializerOptions 
            { 
                WriteIndented = true 
            });
        }
        catch
        {
            return jsonString;
        }
    }
}


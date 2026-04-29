using Microsoft.AspNetCore.Mvc;
using ms_neto_simple_producer_dotnet.Services;
using System.Text.Json;

namespace ms_neto_simple_producer_dotnet.Controllers;

[ApiController]
public class ComprasAddController : ControllerBase
{
    private readonly IComprasAddService _comprasAddService;
    private readonly ILogger<ComprasAddController> _logger;

    public ComprasAddController(
        IComprasAddService comprasAddService,
        ILogger<ComprasAddController> logger)
    {
        _comprasAddService = comprasAddService;
        _logger = logger;
    }

    [HttpPost("/compras-add")]
    public async Task<IActionResult> ComprasAdd()
    {
        try
        {
            _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
            _logger.LogInformation("📥 RECIBIENDO REQUEST EN /compras-add");
            _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
            
            // Leer el body raw ANTES de deserializar
            Request.EnableBuffering();
            Request.Body.Position = 0;
            using var reader = new StreamReader(Request.Body, leaveOpen: true, encoding: System.Text.Encoding.UTF8);
            var rawBody = await reader.ReadToEndAsync();
            Request.Body.Position = 0; // Resetear para que el model binding pueda leerlo
            
            _logger.LogInformation("📄 Body Raw recibido (bytes): {Length} bytes", rawBody.Length);
            _logger.LogInformation("───────────────────────────────────────────────────────────────────────────────");
            _logger.LogInformation("{RawBody}", rawBody);
            _logger.LogInformation("───────────────────────────────────────────────────────────────────────────────");
            
            // Validar que el body no esté vacío
            if (string.IsNullOrWhiteSpace(rawBody))
            {
                _logger.LogWarning("⚠️  El body está vacío o es null");
                return BadRequest(new { MessageId = string.Empty, Mensaje = "El body de la petición está vacío" });
            }
            
            // Analizar el JSON y determinar el formato
            _logger.LogInformation("🔍 Analizando estructura del JSON recibido:");
            com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd? comprasAdd = null;
            
            try
            {
                var jsonDoc = JsonDocument.Parse(rawBody);
                var root = jsonDoc.RootElement;
                
                // Detectar si viene en formato español (operacion/transaccion) o inglés (operation/transaction)
                bool tieneOperacionEspanol = root.TryGetProperty("operacion", out var operacionEspanol);
                bool tieneTransaccionEspanol = root.TryGetProperty("transaccion", out var transaccionEspanol);
                bool tieneOperationIngles = root.TryGetProperty("operation", out var operationIngles);
                bool tieneTransactionIngles = root.TryGetProperty("transaction", out var transactionIngles);
                
                _logger.LogInformation("   - Tiene 'operacion' (español): {Has}", tieneOperacionEspanol);
                _logger.LogInformation("   - Tiene 'transaccion' (español): {Has}", tieneTransaccionEspanol);
                _logger.LogInformation("   - Tiene 'operation' (inglés): {Has}", tieneOperationIngles);
                _logger.LogInformation("   - Tiene 'transaction' (inglés): {Has}", tieneTransactionIngles);
                
                // Si viene en formato español, transformarlo al formato esperado
                if (tieneOperacionEspanol || tieneTransaccionEspanol)
                {
                    _logger.LogInformation("🔄 Detectado formato español, transformando al formato esperado...");
                    
                    // Construir el objeto ComprasAdd con la estructura correcta
                    comprasAdd = new com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd();
                    
                    // Transformar "operacion" (español) a "operation" (inglés)
                    if (tieneOperacionEspanol && operacionEspanol.ValueKind == JsonValueKind.Object)
                    {
                        // Serializar la operación completa como JSON string dentro de operation.message
                        var operacionJson = operacionEspanol.GetRawText();
                        
                        comprasAdd.Operation = new com.gs.ftt.producer.Operation
                        {
                            Messageid = $"msg-{DateTimeOffset.UtcNow.ToUnixTimeSeconds()}",
                            Message = operacionJson, // La operación completa como JSON string
                            Timestamp = DateTimeOffset.UtcNow.ToString("yyyy-MM-ddTHH:mm:ssZ")
                        };
                        
                        _logger.LogInformation("   ✅ Operation creada desde 'operacion' (español)");
                        _logger.LogInformation("      - MessageId: {MessageId}", comprasAdd.Operation.Messageid);
                        _logger.LogInformation("      - Message (tamaño): {Size} bytes", operacionJson.Length);
                    }
                    else
                    {
                        _logger.LogWarning("   ⚠️  'operacion' no es un objeto válido o está ausente");
                    }
                    
                    // Transformar "transaccion" (español) a "transaction" (inglés)
                    if (tieneTransaccionEspanol && transaccionEspanol.ValueKind == JsonValueKind.Object)
                    {
                        comprasAdd.Transaction = new com.gs.ftt.producer.Transaction();
                        
                        if (transaccionEspanol.TryGetProperty("id", out var id))
                            comprasAdd.Transaction.Id = id.GetString();
                        
                        if (transaccionEspanol.TryGetProperty("fechaHora", out var fechaHora))
                            comprasAdd.Transaction.FechaHora = fechaHora.GetString();
                        
                        if (transaccionEspanol.TryGetProperty("nombre", out var nombre))
                            comprasAdd.Transaction.Nombre = nombre.GetString();
                        
                        if (transaccionEspanol.TryGetProperty("accion", out var accion))
                            comprasAdd.Transaction.Accion = accion.GetString();
                        
                        if (transaccionEspanol.TryGetProperty("fechaInicioProceso", out var fechaInicioProceso))
                            comprasAdd.Transaction.FechaInicioProceso = fechaInicioProceso.GetString();
                        
                        if (transaccionEspanol.TryGetProperty("fechaFinProceso", out var fechaFinProceso))
                            comprasAdd.Transaction.FechaFinProceso = fechaFinProceso.GetString();
                        
                        _logger.LogInformation("   ✅ Transaction creada desde 'transaccion' (español)");
                        _logger.LogInformation("      - Id: {Id}", comprasAdd.Transaction.Id ?? "NULL");
                        _logger.LogInformation("      - Nombre: {Nombre}", comprasAdd.Transaction.Nombre ?? "NULL");
                    }
                    else
                    {
                        _logger.LogWarning("   ⚠️  'transaccion' no es un objeto válido o está ausente");
                    }
                }
                // Si viene en formato inglés, deserializar directamente
                else if (tieneOperationIngles || tieneTransactionIngles)
                {
                    _logger.LogInformation("✅ Detectado formato inglés, deserializando directamente...");
                    
                    var options = new JsonSerializerOptions
                    {
                        PropertyNameCaseInsensitive = true,
                        PropertyNamingPolicy = JsonNamingPolicy.CamelCase
                    };
                    comprasAdd = JsonSerializer.Deserialize<com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd>(rawBody, options);
                    
                    if (comprasAdd == null)
                    {
                        _logger.LogError("❌ ERROR: La deserialización retornó null");
                        _logger.LogError("   Body recibido: {RawBody}", rawBody);
                        return BadRequest(new { MessageId = string.Empty, Mensaje = "El objeto deserializado es null" });
                    }
                    
                    _logger.LogInformation("✅ Deserialización exitosa");
                }
                else
                {
                    _logger.LogError("❌ ERROR: El JSON no contiene 'operacion'/'transaccion' ni 'operation'/'transaction'");
                    return BadRequest(new { MessageId = string.Empty, Mensaje = "El JSON debe contener 'operacion'/'transaccion' o 'operation'/'transaction'" });
                }
            }
            catch (JsonException jsonEx)
            {
                _logger.LogError(jsonEx, "❌ Error al parsear el JSON");
                _logger.LogError("   Mensaje: {Message}", jsonEx.Message);
                _logger.LogError("   Body que causó el error: {RawBody}", rawBody);
                return BadRequest(new { MessageId = string.Empty, Mensaje = $"Error al parsear JSON: {jsonEx.Message}" });
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "❌ Error inesperado al procesar el JSON");
                _logger.LogError("   Tipo: {Type}", ex.GetType().Name);
                _logger.LogError("   Mensaje: {Message}", ex.Message);
                _logger.LogError("   Body: {RawBody}", rawBody);
                return BadRequest(new { MessageId = string.Empty, Mensaje = $"Error al procesar JSON: {ex.Message}" });
            }
            
            // Validar que el objeto se haya construido correctamente
            if (comprasAdd == null)
            {
                _logger.LogError("❌ El objeto comprasAdd es null después del procesamiento");
                return BadRequest(new { MessageId = string.Empty, Mensaje = "El objeto comprasAdd no pudo ser construido" });
            }
            
            // Log del objeto procesado
            _logger.LogInformation("📦 Objeto ComprasAdd procesado:");
            _logger.LogInformation("   comprasAdd es null: {IsNull}", comprasAdd == null);
            _logger.LogInformation("   Operation es null: {IsNull}", comprasAdd?.Operation == null);
            _logger.LogInformation("   Transaction es null: {IsNull}", comprasAdd?.Transaction == null);
            
            if (comprasAdd.Operation != null)
            {
                _logger.LogInformation("   ✅ Operation presente:");
                _logger.LogInformation("      - MessageId: '{MessageId}'", comprasAdd.Operation.Messageid ?? "NULL");
                _logger.LogInformation("      - Message (tamaño): {Size} bytes", comprasAdd.Operation.Message?.Length ?? 0);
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
            
            // Serializar el objeto procesado para ver cómo se ve
            var serializeOptions = new JsonSerializerOptions
            {
                PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
                WriteIndented = true
            };
            var serializedReceived = JsonSerializer.Serialize(comprasAdd, serializeOptions);
            _logger.LogInformation("📤 Objeto procesado serializado (camelCase):");
            _logger.LogInformation("{Serialized}", serializedReceived);
            _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
            
            var messageId = _comprasAddService.ComprasAdd(comprasAdd);
            var resultado = new { MessageId = messageId, Mensaje = "Operación Exitosa." };
            return Ok(resultado);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "❌ Error processing compras-add request");
            _logger.LogError("Stack trace: {StackTrace}", ex.StackTrace);
            return StatusCode(500, new { MessageId = string.Empty, Mensaje = $"Error: {ex.Message}" });
        }
    }
}


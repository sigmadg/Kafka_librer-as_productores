using Microsoft.AspNetCore.Mvc;
using ms_neto_simple_producer_dotnet.DTO;
using ms_neto_simple_producer_dotnet.Services;
using System.Text.Json;

namespace ms_neto_simple_producer_dotnet.Controllers;

[ApiController]
public class AdminController : ControllerBase
{
    private readonly IVentasAddService _ventasAddService;
    private readonly ILogger<AdminController> _logger;

    public AdminController(
        IVentasAddService ventasAddService,
        ILogger<AdminController> logger)
    {
        _ventasAddService = ventasAddService;
        _logger = logger;
    }

    [HttpPost("/ventas-add")]
    public async Task<IActionResult> VentasAdd()
    {
        try
        {
            _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
            _logger.LogInformation("📥 RECIBIENDO REQUEST EN /ventas-add");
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
            
            // Ahora deserializar manualmente
            VentasAdd? ventasAdd = null;
            if (!string.IsNullOrWhiteSpace(rawBody))
            {
                try
                {
                    var options = new JsonSerializerOptions
                    {
                        PropertyNameCaseInsensitive = true,
                        PropertyNamingPolicy = JsonNamingPolicy.CamelCase
                    };
                    ventasAdd = JsonSerializer.Deserialize<VentasAdd>(rawBody, options);
                    _logger.LogInformation("✅ Deserialización exitosa");
                }
                catch (Exception deserializeEx)
                {
                    _logger.LogError(deserializeEx, "❌ Error al deserializar el body");
                    _logger.LogError("Body que causó el error: {RawBody}", rawBody);
                    return BadRequest(new ResultadoDto(string.Empty, $"Error al deserializar: {deserializeEx.Message}"));
                }
            }
            else
            {
                _logger.LogWarning("⚠️  El body está vacío o es null");
                return BadRequest(new ResultadoDto(string.Empty, "El body de la petición está vacío"));
            }
            
            // Log del objeto deserializado
            _logger.LogInformation("📦 Objeto VentasAdd deserializado:");
            _logger.LogInformation("   ventasAdd es null: {IsNull}", ventasAdd == null);
            _logger.LogInformation("   Operation es null: {IsNull}", ventasAdd?.Operation == null);
            _logger.LogInformation("   Transaction es null: {IsNull}", ventasAdd?.Transaction == null);
            
            if (ventasAdd?.Operation != null)
            {
                _logger.LogInformation("   ✅ Operation presente:");
                _logger.LogInformation("      - MessageId: '{MessageId}'", ventasAdd.Operation.Messageid ?? "NULL");
                _logger.LogInformation("      - Message: '{Message}'", ventasAdd.Operation.Message ?? "NULL");
                _logger.LogInformation("      - Timestamp: '{Timestamp}'", ventasAdd.Operation.Timestamp ?? "NULL");
            }
            else
            {
                _logger.LogWarning("   ⚠️  Operation es NULL");
            }
            
            if (ventasAdd?.Transaction != null)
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
            
            // Serializar el objeto recibido para ver cómo se ve
            var serializeOptions = new JsonSerializerOptions
            {
                PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
                WriteIndented = true
            };
            var serializedReceived = JsonSerializer.Serialize(ventasAdd, serializeOptions);
            _logger.LogInformation("📤 Objeto serializado (camelCase):");
            _logger.LogInformation("{Serialized}", serializedReceived);
            _logger.LogInformation("═══════════════════════════════════════════════════════════════════════════════");
            
            if (ventasAdd == null)
            {
                _logger.LogError("❌ El objeto ventasAdd es null después de deserializar");
                return BadRequest(new ResultadoDto(string.Empty, "El body de la petición no puede ser null"));
            }
            
            var uuidAsString = _ventasAddService.VentasAdd(ventasAdd);
            var resultado = new ResultadoDto(uuidAsString, "Operacion Exitosa.");
            return Ok(resultado);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "❌ Error processing ventas-add request");
            _logger.LogError("Stack trace: {StackTrace}", ex.StackTrace);
            return StatusCode(500, new ResultadoDto(string.Empty, $"Error: {ex.Message}"));
        }
    }
}


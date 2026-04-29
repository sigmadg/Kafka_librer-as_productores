using Microsoft.AspNetCore.Mvc;
using ms_neto_simple_producer_dotnet.DTO;
using ms_neto_simple_producer_dotnet.Services;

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
    public IActionResult VentasAdd([FromBody] VentasAdd ventasAdd)
    {
        try
        {
            var uuidAsString = _ventasAddService.VentasAdd(ventasAdd);
            var resultado = new ResultadoDto(uuidAsString, "Operacion Exitosa.");
            return Ok(resultado);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error processing ventas-add request");
            return StatusCode(500, new ResultadoDto(string.Empty, $"Error: {ex.Message}"));
        }
    }
}


using Microsoft.AspNetCore.Mvc;

namespace ms_neto_simple_producer_dotnet.Controllers;

[ApiController]
[Route("api/[controller]")]
public class HealthController : ControllerBase
{
    [HttpGet]
    public IActionResult Get()
    {
        return Ok(new
        {
            status = "healthy",
            service = "ms-neto-simple-producer-dotnet",
            timestamp = DateTime.UtcNow
        });
    }
}


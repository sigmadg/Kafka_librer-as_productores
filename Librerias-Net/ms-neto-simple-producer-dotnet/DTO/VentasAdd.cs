namespace ms_neto_simple_producer_dotnet.DTO;

public class VentasAdd
{
    public string? Id { get; set; }
    public Operacion? Operacion { get; set; }
    public Dictionary<string, object>? Datos { get; set; }
}

public class Operacion
{
    public string? Tipo { get; set; }
    public DateTime? Fecha { get; set; }
    public string? Descripcion { get; set; }
}


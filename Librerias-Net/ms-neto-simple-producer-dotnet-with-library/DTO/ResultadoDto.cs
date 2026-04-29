namespace ms_neto_simple_producer_dotnet.DTO;

public class ResultadoDto
{
    public string Folio { get; set; }
    public string Mensaje { get; set; }

    public ResultadoDto(string folio, string mensaje)
    {
        Folio = folio;
        Mensaje = mensaje;
    }
}


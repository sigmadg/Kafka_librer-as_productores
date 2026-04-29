using System.Text.Json.Serialization;
using com.gs.ftt.producer;

namespace ms_neto_simple_producer_dotnet.DTO;

public class VentasAdd
{
    /// <summary>
    /// Gets or sets the Operation
    /// </summary>
    [JsonPropertyName("operation")]
    public Operation? Operation { get; set; }
    
    /// <summary>
    /// Gets or sets the Transaction
    /// </summary>
    [JsonPropertyName("transaction")]
    public Transaction? Transaction { get; set; }
}


using Newtonsoft.Json;
using com.gs.demo.test.v1.model.demo.add;

namespace ms_neto_simple_producer_dotnet.Models;

/// <summary>
/// Wrapper class for DemoAdd that includes the actual data properties
/// This is a temporary workaround until DemoAdd is regenerated with Schema Registry
/// Uses Newtonsoft.Json attributes because the producer uses Newtonsoft.Json
/// </summary>
[JsonObject(MemberSerialization.OptIn)]
public class DemoAddWrapper : DemoAdd
{
    [JsonProperty("transaction")]
    public TransactionData? Transaction { get; set; }
    
    [JsonProperty("operation")]
    public OperationData? Operation { get; set; }
    
    // Override ToString to ensure serialization includes properties
    public override string ToString()
    {
        return JsonConvert.SerializeObject(this, new JsonSerializerSettings
        {
            NullValueHandling = NullValueHandling.Ignore
        });
    }
}

[JsonObject(MemberSerialization.OptIn)]
public class TransactionData
{
    [JsonProperty("id")]
    public string? Id { get; set; }
    
    [JsonProperty("fechaHora")]
    public string? FechaHora { get; set; }
    
    [JsonProperty("nombre")]
    public string? Nombre { get; set; }
    
    [JsonProperty("accion")]
    public string? Accion { get; set; }
    
    [JsonProperty("fechaInicioProceso")]
    public string? FechaInicioProceso { get; set; }
    
    [JsonProperty("fechaFinProceso")]
    public string? FechaFinProceso { get; set; }
}

[JsonObject(MemberSerialization.OptIn)]
public class OperationData
{
    [JsonProperty("messageId")]
    public string? MessageId { get; set; }
    
    [JsonProperty("message")]
    public string? Message { get; set; }
    
    [JsonProperty("timestamp")]
    public string? Timestamp { get; set; }
}


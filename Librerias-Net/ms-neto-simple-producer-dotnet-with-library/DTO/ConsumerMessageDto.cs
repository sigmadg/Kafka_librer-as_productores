namespace ms_neto_simple_producer_dotnet.DTO;

public class ConsumerMessageDto
{
    public string? Key { get; set; }
    public string? Value { get; set; }
    public string? Topic { get; set; }
    public int Partition { get; set; }
    public long Offset { get; set; }
    public DateTime Timestamp { get; set; }
}


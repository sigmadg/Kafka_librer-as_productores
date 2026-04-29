namespace ms_neto_simple_producer_dotnet.Services;

public class KafkaProducerConfig
{
    public string BootstrapServers { get; set; } = "localhost:9093";
    public int PollDuration { get; set; } = 4000;
    public int InitialPollDuration { get; set; } = 4000;
    public int DurationChunk { get; set; } = 100;
    public string EnabledBeans { get; set; } = "ventas-add";
    public string? Topic { get; set; }
    public bool Secure { get; set; } = false;
    public string SecurityProtocol { get; set; } = "SSL";
    public string? SslTruststoreLocation { get; set; }
    public string? SslTruststorePassword { get; set; }
    public string? SslKeystoreLocation { get; set; }
    public string? SslKeystorePassword { get; set; }
    public string? SslKeyPassword { get; set; }
    public string SslKeystoreType { get; set; } = "JKS";
    public string SslTruststoreType { get; set; } = "JKS";
}


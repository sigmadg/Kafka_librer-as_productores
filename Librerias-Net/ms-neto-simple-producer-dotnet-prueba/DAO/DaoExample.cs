namespace ms_neto_simple_producer_dotnet.DAO;

public class DaoExample
{
    private readonly ILogger<DaoExample> _logger;

    public DaoExample(ILogger<DaoExample> logger)
    {
        _logger = logger;
    }

    public void SaveSuccess(string message, string id, string topic)
    {
        _logger.LogInformation("I'm in Dao");
        _logger.LogInformation("Success publication in topic: {Topic}, With ID: {Id}, Saving message: {Message}", 
            topic, id, message);
    }

    public void SaveError(string message, string id, string topic, string key)
    {
        _logger.LogInformation("I'm in Dao");
        _logger.LogInformation("Error publication in topic: {Topic}, With ID: {Id}, Saving message: {Message}", 
            topic, id, message);
    }
}


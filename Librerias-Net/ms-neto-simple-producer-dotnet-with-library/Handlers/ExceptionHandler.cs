using ms_neto_simple_producer_dotnet.DAO;

namespace ms_neto_simple_producer_dotnet.Handlers;

public class ExceptionHandler
{
    private readonly DaoExample _daoExample;
    private readonly ILogger<ExceptionHandler> _logger;

    public ExceptionHandler(DaoExample daoExample, ILogger<ExceptionHandler> logger)
    {
        _daoExample = daoExample;
        _logger = logger;
    }

    public void Handle(string id, string topic, string? key, string message, Exception exception)
    {
        _logger.LogError(exception, $"Error handling publication {id} {topic} {key} {message}");
        _daoExample.SaveError(message, id, topic, key ?? string.Empty);
    }
}


using ms_neto_simple_producer_dotnet.DAO;

namespace ms_neto_simple_producer_dotnet.Handlers;

public class SuccessHandler
{
    private readonly DaoExample _daoExample;
    private readonly ILogger<SuccessHandler> _logger;

    public SuccessHandler(DaoExample daoExample, ILogger<SuccessHandler> logger)
    {
        _daoExample = daoExample;
        _logger = logger;
    }

    public void Handle(string id, string topic, string? key, object message)
    {
        _logger.LogInformation($"Success handling success publication {id} {topic} {key} {message}");
        _daoExample.SaveSuccess(message.ToString() ?? string.Empty, id, topic);
    }
}


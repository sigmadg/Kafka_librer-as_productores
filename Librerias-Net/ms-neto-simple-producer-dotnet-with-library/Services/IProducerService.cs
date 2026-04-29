using ms_neto_simple_producer_dotnet.DTO;

namespace ms_neto_simple_producer_dotnet.Services;

/// <summary>
/// Service interface for sending messages to Kafka using the secure producer library
/// Dynamically adapts to any producer configuration in appsettings.json
/// Bean names are generated from asyncApiData.topicos.nombre and asyncApiData.topicos.accion
/// </summary>
public interface IProducerService
{
    /// <summary>
    /// Sends a message to Kafka using the secure producer library
    /// </summary>
    /// <param name="data">The message data (DTO)</param>
    /// <param name="beanName">Optional bean name. If not provided, uses the first configured bean.</param>
    /// <returns>Folio/ID of the message</returns>
    string SendMessage(VentasAdd data, string? beanName = null);
}


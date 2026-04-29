using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Gs.Ftt.Producer.Configuration;

namespace com.gs.ftt.producer.neto.prueba.Autoconfig;

/// <summary>
/// Autoconfiguration class for neto-prueba producer.
/// </summary>
public static class NetoPruebaProducerAutoconfig
{
    /// <summary>
    /// Adds secure producer services to the service collection.
    /// </summary>
    /// <param name="services">The service collection.</param>
    /// <param name="configuration">The configuration.</param>
    /// <returns>The service collection for chaining.</returns>
    public static IServiceCollection AddnetopruebaProducer(
        this IServiceCollection services,
        IConfiguration configuration)
    {
        // Add secure producer services
        services.AddSecureProducer(configuration);
        
        return services;
    }
}


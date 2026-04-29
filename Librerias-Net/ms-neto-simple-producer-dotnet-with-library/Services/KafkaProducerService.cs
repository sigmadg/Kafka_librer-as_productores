using Gs.Ftt.Producer.Configuration;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Logging;
using ms_neto_simple_producer_dotnet.DTO;
using ms_neto_simple_producer_dotnet.Models;
using System.Text.Json;
using System.Reflection;

namespace ms_neto_simple_producer_dotnet.Services;

/// <summary>
/// Service for sending messages to Kafka using the secure producer library
/// Dynamically adapts to any producer configuration in appsettings.json
/// Bean names are generated from asyncApiData.topicos.nombre and asyncApiData.topicos.accion
/// (e.g., nombre="COMPRAS" + accion="add" = bean name "compras-add")
/// </summary>
public class KafkaProducerService : IProducerService
{
    private readonly ILogger<KafkaProducerService> _logger;
    private readonly SecureProducerRegistry _registry;
    private readonly IConfiguration _configuration;
    private readonly string _defaultBeanName;

    public KafkaProducerService(
        ILogger<KafkaProducerService> logger,
        SecureProducerRegistry registry,
        IConfiguration configuration)
    {
        _logger = logger;
        _registry = registry;
        _configuration = configuration;

        // Get the first available bean from configuration as default
        _defaultBeanName = ProducerConfigurationHelper.GetFirstBeanName(configuration)
            ?? throw new InvalidOperationException(
                "No producer beans configured in GlobalProducer:Beans. " +
                "Please configure at least one bean in appsettings.json. " +
                "Bean names are generated from asyncApiData.topicos.nombre and asyncApiData.topicos.accion " +
                "(e.g., nombre='COMPRAS' + accion='add' = bean name 'compras-add')");

        _logger.LogInformation(
            "KafkaProducerService initialized with default bean '{DefaultBeanName}'. " +
            "Available beans: {AvailableBeans}",
            _defaultBeanName,
            string.Join(", ", ProducerConfigurationHelper.GetAllBeanNames(configuration)));
    }

    /// <summary>
    /// Sends a message to Kafka using the secure producer library
    /// </summary>
    /// <param name="data">The message data (DTO)</param>
    /// <param name="beanName">Optional bean name. If not provided, uses the first configured bean.</param>
    /// <returns>Folio/ID of the message</returns>
    public string SendMessage(VentasAdd data, string? beanName = null)
    {
        // Use provided bean name or default
        var beanToUse = beanName ?? _defaultBeanName;
        
        _logger.LogInformation(
            "Sending message using bean '{BeanName}' (requested: '{RequestedBeanName}')",
            beanToUse, beanName ?? "default");

        return SendMessageInternal(data, beanToUse);
    }


    /// <summary>
    /// Internal method to send a message using a specific bean
    /// </summary>
    private string SendMessageInternal(VentasAdd ventasAdd, string beanName)
    {
        try
        {
            // Validate that the bean exists in configuration
            var allBeanNames = ProducerConfigurationHelper.GetAllBeanNames(_configuration).ToList();
            if (!allBeanNames.Contains(beanName))
            {
                _logger.LogError(
                    "Bean '{BeanName}' not found in configuration. Available beans: {AvailableBeans}",
                    beanName, string.Join(", ", allBeanNames));
                throw new InvalidOperationException(
                    $"Bean '{beanName}' not found in configuration. " +
                    $"Available beans: {string.Join(", ", allBeanNames)}");
            }

            // Get the ValueClass for this bean and load the type
            var valueClass = ProducerConfigurationHelper.GetBeanValueClass(_configuration, beanName);
            var valueType = !string.IsNullOrWhiteSpace(valueClass)
                ? ProducerConfigurationHelper.LoadType(valueClass)
                : null;

            if (valueType == null && !string.IsNullOrWhiteSpace(valueClass))
            {
                _logger.LogWarning(
                    "Could not load type '{ValueClass}' for bean '{BeanName}'. " +
                    "Make sure the producer library with the model classes is referenced.",
                    valueClass, beanName);
            }

            // Get the producer dynamically using reflection
            var producer = GetProducerDynamically(beanName, valueType);

            if (producer == null)
            {
                _logger.LogError("Producer '{BeanName}' not found in registry. Make sure it's configured in appsettings.json", beanName);
                throw new InvalidOperationException($"Producer '{beanName}' not found in registry");
            }

            // Log input data
            _logger.LogInformation("=== INICIANDO ENVÍO DE MENSAJE ===");
            _logger.LogInformation("Bean: {BeanName}", beanName);
            _logger.LogInformation("ValueType: {ValueType}", valueType?.FullName ?? "null");
            _logger.LogInformation("Input DTO (VentasAdd): {InputData}", 
                System.Text.Json.JsonSerializer.Serialize(ventasAdd, new System.Text.Json.JsonSerializerOptions { WriteIndented = true }));

            // Convert VentasAdd DTO to the appropriate model type
            var messageObject = MapToModel(ventasAdd, valueType);

            // Log mapped object
            var messageObjectJson = Newtonsoft.Json.JsonConvert.SerializeObject(messageObject, Newtonsoft.Json.Formatting.Indented);
            _logger.LogInformation("Mapped Message Object (Type: {Type}): {MappedData}", 
                messageObject.GetType().FullName, messageObjectJson);

            // Send the message using the secure producer
            // The key is optional, you can pass null or a string key
            string key = ventasAdd.Transaccion?.Id ?? Guid.NewGuid().ToString();
            _logger.LogInformation("Message Key: {Key}", key);
            
            // Use reflection to call Send method
            var sendMethod = producer.GetType().GetMethod("Send", new[] { typeof(string), valueType ?? typeof(object) });
            if (sendMethod == null)
            {
                throw new InvalidOperationException($"Send method not found on producer type {producer.GetType().FullName}");
            }

            _logger.LogInformation("Calling Send method on producer type: {ProducerType}", producer.GetType().FullName);
            var folio = sendMethod.Invoke(producer, new[] { key, messageObject })?.ToString()
                ?? throw new InvalidOperationException("Send method returned null");

            _logger.LogInformation("=== MENSAJE ENVIADO EXITOSAMENTE ===");
            _logger.LogInformation("Bean: {BeanName}, Folio: {Folio}, Key: {Key}", beanName, folio, key);
            return folio;
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error sending message to Kafka using bean '{BeanName}'", beanName);
            throw;
        }
    }

    /// <summary>
    /// Gets the producer dynamically using reflection
    /// </summary>
    private object? GetProducerDynamically(string beanName, Type? valueType)
    {
        // Get the generic GetProducer<TKey, TValue> method (not the non-generic one)
        // We need to find the method with 2 generic type parameters
        var methods = typeof(SecureProducerRegistry).GetMethods(BindingFlags.Public | BindingFlags.Instance)
            .Where(m => m.Name == "GetProducer" && m.IsGenericMethod && m.GetGenericArguments().Length == 2)
            .ToList();

        if (methods.Count == 0)
        {
            _logger.LogError("Generic GetProducer<TKey, TValue> method not found in SecureProducerRegistry");
            return null;
        }

        // Use the first generic method found (should be GetProducer<TKey, TValue>)
        var genericMethodDefinition = methods[0];

        if (valueType == null)
        {
            // Fallback: try to get producer with object type
            var fallbackGenericMethod = genericMethodDefinition.MakeGenericMethod(typeof(string), typeof(object));
            return fallbackGenericMethod.Invoke(_registry, new object[] { beanName });
        }

        // Make it generic with string key and the value type
        var genericMethod = genericMethodDefinition.MakeGenericMethod(typeof(string), valueType);
        
        // Invoke it
        return genericMethod.Invoke(_registry, new object[] { beanName });
    }

    /// <summary>
    /// Maps VentasAdd DTO to the appropriate model type based on configuration
    /// </summary>
    private object MapToModel(VentasAdd ventasAdd, Type? valueType)
    {
        _logger.LogInformation("MapToModel: Starting mapping. ValueType: {ValueType}", valueType?.FullName ?? "null");
        
        // If we have a specific type, try to create an instance
        if (valueType != null)
        {
            // Try to create an instance using Activator
            try
            {
                var instance = Activator.CreateInstance(valueType);
                if (instance != null)
                {
                    _logger.LogInformation("MapToModel: Created instance of type {Type}", valueType.FullName);
                    // Try to map properties if they exist
                    MapProperties(instance, ventasAdd);
                    
                    // Log the mapped instance
                    var mappedJson = Newtonsoft.Json.JsonConvert.SerializeObject(instance, Newtonsoft.Json.Formatting.Indented);
                    _logger.LogInformation("MapToModel: Mapped instance content: {MappedContent}", mappedJson);
                    
                    return instance;
                }
            }
            catch (Exception ex)
            {
                _logger.LogWarning(ex, "Could not create instance of type {Type}, using fallback mapping", valueType.FullName);
            }
        }

        // Fallback: create a dynamic object or use a wrapper
        // For now, create a simple object that can be serialized
        var result = new
        {
            Transaction = ventasAdd.Transaccion != null ? new
            {
                Id = ventasAdd.Transaccion.Id,
                FechaHora = ventasAdd.Transaccion.FechaHora,
                Nombre = ventasAdd.Transaccion.Nombre,
                Accion = ventasAdd.Transaccion.Accion,
                FechaInicioProceso = ventasAdd.Transaccion.FechaInicioProceso,
                FechaFinProceso = ventasAdd.Transaccion.FechaFinProceso
            } : null,
            Operation = ventasAdd.Operacion != null ? new
            {
                MessageId = ventasAdd.Operacion.IdVenta,
                Message = JsonSerializer.Serialize(ventasAdd.Operacion, new JsonSerializerOptions 
                { 
                    WriteIndented = false,
                    DefaultIgnoreCondition = System.Text.Json.Serialization.JsonIgnoreCondition.WhenWritingNull
                }),
                Timestamp = ventasAdd.Operacion.FechaOperacion ?? DateTime.UtcNow.ToString("o")
            } : null
        };

        // Log the data being sent for debugging
        var jsonString = Newtonsoft.Json.JsonConvert.SerializeObject(result, new Newtonsoft.Json.JsonSerializerSettings
        {
            NullValueHandling = Newtonsoft.Json.NullValueHandling.Ignore,
            Formatting = Newtonsoft.Json.Formatting.Indented
        });
        
        _logger.LogInformation("MapToModel: Using fallback mapping. Mapped data: {JsonData}", jsonString);

        return result;
    }

    /// <summary>
    /// Maps properties from VentasAdd to the target model instance
    /// </summary>
    private void MapProperties(object target, VentasAdd ventasAdd)
    {
        if (target == null || ventasAdd == null)
            return;

        _logger.LogInformation("MapProperties: Starting property mapping");
        _logger.LogInformation("MapProperties: Source (VentasAdd): {Source}", 
            Newtonsoft.Json.JsonConvert.SerializeObject(ventasAdd, Newtonsoft.Json.Formatting.Indented));

        var targetType = target.GetType();
        
        // Map Transaction: Transaccion -> Transaction
        if (ventasAdd.Transaccion != null)
        {
            var transactionProperty = targetType.GetProperty("Transaction", BindingFlags.Public | BindingFlags.Instance);
            if (transactionProperty != null && transactionProperty.CanWrite)
            {
                var transactionType = transactionProperty.PropertyType;
                var transactionInstance = Activator.CreateInstance(transactionType);
                
                if (transactionInstance != null)
                {
                    // Map properties from Transaccion to Transaction
                    MapProperty(transactionInstance, transactionType, "Id", ventasAdd.Transaccion.Id);
                    MapProperty(transactionInstance, transactionType, "Fechahora", ventasAdd.Transaccion.FechaHora);
                    MapProperty(transactionInstance, transactionType, "Nombre", ventasAdd.Transaccion.Nombre);
                    MapProperty(transactionInstance, transactionType, "Accion", ventasAdd.Transaccion.Accion);
                    MapProperty(transactionInstance, transactionType, "Fechainicioproceso", ventasAdd.Transaccion.FechaInicioProceso);
                    MapProperty(transactionInstance, transactionType, "Fechafinproceso", ventasAdd.Transaccion.FechaFinProceso);
                    
                    transactionProperty.SetValue(target, transactionInstance);
                    _logger.LogInformation("MapProperties: Mapped Transaction successfully");
                }
            }
        }

        // Map Operation: Operacion -> Operation
        if (ventasAdd.Operacion != null)
        {
            var operationProperty = targetType.GetProperty("Operation", BindingFlags.Public | BindingFlags.Instance);
            if (operationProperty != null && operationProperty.CanWrite)
            {
                var operationType = operationProperty.PropertyType;
                var operationInstance = Activator.CreateInstance(operationType);
                
                if (operationInstance != null)
                {
                    // Map properties from Operacion to Operation
                    // Note: Operation expects messageId, message, timestamp
                    
                    // Map messageId - use IdVenta if available, otherwise use transaction ID or generate one
                    var messageId = ventasAdd.Operacion.IdVenta 
                        ?? ventasAdd.Transaccion?.Id 
                        ?? Guid.NewGuid().ToString();
                    
                    _logger.LogInformation("MapProperties: Mapping Operation.Messageid from IdVenta='{IdVenta}', Transaction.Id='{TransactionId}', Final='{MessageId}'", 
                        ventasAdd.Operacion.IdVenta ?? "null", 
                        ventasAdd.Transaccion?.Id ?? "null", 
                        messageId);
                    
                    // Set the property directly to ensure it works
                    var messageIdProperty = operationType.GetProperty("Messageid", BindingFlags.Public | BindingFlags.Instance | BindingFlags.IgnoreCase);
                    if (messageIdProperty != null && messageIdProperty.CanWrite)
                    {
                        messageIdProperty.SetValue(operationInstance, messageId);
                        _logger.LogInformation("MapProperties: Successfully set Operation.Messageid = {MessageId}", messageId);
                    }
                    else
                    {
                        _logger.LogWarning("MapProperties: Could not find or set Messageid property on Operation type");
                    }
                    
                    // Serialize the entire Operacion object as the message
                    var operacionJson = Newtonsoft.Json.JsonConvert.SerializeObject(ventasAdd.Operacion, 
                        new Newtonsoft.Json.JsonSerializerSettings 
                        { 
                            NullValueHandling = Newtonsoft.Json.NullValueHandling.Ignore,
                            Formatting = Newtonsoft.Json.Formatting.None
                        });
                    
                    // Set the Message property directly
                    var messageProperty = operationType.GetProperty("Message", BindingFlags.Public | BindingFlags.Instance | BindingFlags.IgnoreCase);
                    if (messageProperty != null && messageProperty.CanWrite)
                    {
                        messageProperty.SetValue(operationInstance, operacionJson);
                        _logger.LogInformation("MapProperties: Successfully set Operation.Message (length: {Length})", operacionJson.Length);
                        _logger.LogInformation("MapProperties: Operation.Message preview (first 300 chars): {Preview}", 
                            operacionJson.Length > 300 ? operacionJson.Substring(0, 300) + "..." : operacionJson);
                    }
                    else
                    {
                        _logger.LogWarning("MapProperties: Could not find or set Message property on Operation type");
                    }
                    
                    // Map timestamp
                    var timestamp = ventasAdd.Operacion.FechaOperacion ?? DateTime.UtcNow.ToString("o");
                    
                    // Set the Timestamp property directly
                    var timestampProperty = operationType.GetProperty("Timestamp", BindingFlags.Public | BindingFlags.Instance | BindingFlags.IgnoreCase);
                    if (timestampProperty != null && timestampProperty.CanWrite)
                    {
                        timestampProperty.SetValue(operationInstance, timestamp);
                        _logger.LogInformation("MapProperties: Successfully set Operation.Timestamp = {Timestamp}", timestamp);
                    }
                    else
                    {
                        _logger.LogWarning("MapProperties: Could not find or set Timestamp property on Operation type");
                    }
                    
                    operationProperty.SetValue(target, operationInstance);
                    
                    // Log the complete Operation object
                    var operationJson = Newtonsoft.Json.JsonConvert.SerializeObject(operationInstance, Newtonsoft.Json.Formatting.Indented);
                    _logger.LogInformation("MapProperties: Complete Operation object: {Operation}", operationJson);
                }
            }
        }
        
        // Log final result
        var finalJson = Newtonsoft.Json.JsonConvert.SerializeObject(target, Newtonsoft.Json.Formatting.Indented);
        _logger.LogInformation("MapProperties: Final mapped object: {Final}", finalJson);
    }
    
    /// <summary>
    /// Maps a single property value
    /// </summary>
    private void MapProperty(object target, Type targetType, string propertyName, object? value)
    {
        if (value == null)
            return;
            
        var property = targetType.GetProperty(propertyName, BindingFlags.Public | BindingFlags.Instance | BindingFlags.IgnoreCase);
        if (property != null && property.CanWrite)
        {
            try
            {
                // Try direct assignment
                if (property.PropertyType.IsAssignableFrom(value.GetType()))
                {
                    property.SetValue(target, value);
                }
                else
                {
                    // Try conversion
                    var convertedValue = Convert.ChangeType(value, property.PropertyType);
                    property.SetValue(target, convertedValue);
                }
            }
            catch (Exception ex)
            {
                _logger.LogWarning(ex, "MapProperty: Could not map property {PropertyName} with value {Value}", propertyName, value);
            }
        }
    }

    /// <summary>
    /// Maps nested properties from source to target
    /// </summary>
    private void MapNestedProperties(object target, Type targetType, string propertyName, object source)
    {
        var property = targetType.GetProperty(propertyName, BindingFlags.Public | BindingFlags.Instance);
        if (property != null && property.CanWrite)
        {
            var sourceType = source.GetType();
            var targetPropertyType = property.PropertyType;
            
            // Try to create an instance of the target property type
            try
            {
                var nestedInstance = Activator.CreateInstance(targetPropertyType);
                if (nestedInstance != null)
                {
                    // Map properties from source to nested instance
                    foreach (var sourceProp in sourceType.GetProperties(BindingFlags.Public | BindingFlags.Instance))
                    {
                        var targetProp = targetPropertyType.GetProperty(sourceProp.Name, BindingFlags.Public | BindingFlags.Instance);
                        if (targetProp != null && targetProp.CanWrite)
                        {
                            var value = sourceProp.GetValue(source);
                            if (value != null)
                            {
                                try
                                {
                                    targetProp.SetValue(nestedInstance, value);
                                }
                                catch
                                {
                                    // Type mismatch, skip
                                }
                            }
                        }
                    }
                    property.SetValue(target, nestedInstance);
                }
            }
            catch
            {
                // Could not create instance, skip
            }
        }
    }
}


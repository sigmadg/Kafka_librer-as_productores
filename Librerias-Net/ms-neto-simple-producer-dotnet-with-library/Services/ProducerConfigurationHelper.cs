using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using System.Reflection;
using System.IO;

namespace ms_neto_simple_producer_dotnet.Services;

/// <summary>
/// Helper class to dynamically configure producer based on appsettings.json
/// </summary>
public static class ProducerConfigurationHelper
{
    /// <summary>
    /// Converts kebab-case to camelCase (e.g., "demo-test" -> "DemoTest")
    /// </summary>
    private static string KebabToCamelCase(string input)
    {
        if (string.IsNullOrWhiteSpace(input))
            return string.Empty;

        return string.Join("", input.Split('-').Select(x => 
            string.IsNullOrEmpty(x) ? "" : char.ToUpper(x[0]) + (x.Length > 1 ? x.Substring(1).ToLower() : "")));
    }

    /// <summary>
    /// Gets the ClientId from configuration and determines the autoconfiguration method name
    /// </summary>
    public static string GetAutoconfigMethodName(IConfiguration configuration)
    {
        var clientId = configuration["GlobalProducer:ClientId"];
        if (string.IsNullOrWhiteSpace(clientId))
        {
            throw new InvalidOperationException("GlobalProducer:ClientId is not configured in appsettings.json");
        }

        var camelCase = KebabToCamelCase(clientId);
        return $"Add{camelCase}Producer";
    }

    /// <summary>
    /// Gets the first bean name from GlobalProducer:Beans configuration
    /// </summary>
    public static string? GetFirstBeanName(IConfiguration configuration)
    {
        var beansSection = configuration.GetSection("GlobalProducer:Beans");
        if (!beansSection.Exists())
        {
            return null;
        }

        var firstBean = beansSection.GetChildren().FirstOrDefault();
        return firstBean?.Key;
    }

    /// <summary>
    /// Gets the ValueClass for a specific bean
    /// </summary>
    public static string? GetBeanValueClass(IConfiguration configuration, string beanName)
    {
        return configuration[$"GlobalProducer:Beans:{beanName}:ValueClass"];
    }

    /// <summary>
    /// Gets the Topic for a specific bean
    /// </summary>
    public static string? GetBeanTopic(IConfiguration configuration, string beanName)
    {
        return configuration[$"GlobalProducer:Beans:{beanName}:Topic"];
    }

    /// <summary>
    /// Gets all bean names from configuration
    /// </summary>
    public static IEnumerable<string> GetAllBeanNames(IConfiguration configuration)
    {
        var beansSection = configuration.GetSection("GlobalProducer:Beans");
        if (!beansSection.Exists())
        {
            return Enumerable.Empty<string>();
        }

        return beansSection.GetChildren().Select(c => c.Key);
    }

    /// <summary>
    /// Dynamically invokes the autoconfiguration method using reflection
    /// </summary>
    public static IServiceCollection InvokeAutoconfigMethod(
        IServiceCollection services,
        IConfiguration configuration,
        Assembly? assembly = null)
    {
        var methodName = GetAutoconfigMethodName(configuration);
        
        // Get all assemblies to search
        var assembliesToSearch = new List<Assembly>();
        
        if (assembly != null)
        {
            assembliesToSearch.Add(assembly);
        }
        
        // Add all currently loaded assemblies
        assembliesToSearch.AddRange(AppDomain.CurrentDomain.GetAssemblies());
        
        // Try to load referenced assemblies from the entry assembly
        try
        {
            var entryAssembly = Assembly.GetExecutingAssembly();
            if (entryAssembly != null)
            {
                assembliesToSearch.Add(entryAssembly);
                
                // Try to load referenced assemblies
                foreach (var referencedAssemblyName in entryAssembly.GetReferencedAssemblies())
                {
                    try
                    {
                        var referencedAssembly = Assembly.Load(referencedAssemblyName);
                        if (!assembliesToSearch.Contains(referencedAssembly))
                        {
                            assembliesToSearch.Add(referencedAssembly);
                        }
                    }
                    catch
                    {
                        // Skip if can't load
                    }
                }
            }
        }
        catch
        {
            // Continue if can't get entry assembly
        }
        
        // Try to explicitly load the producer library assembly based on ClientId
        // The library name follows the pattern: LibraryProducer{unidad}{dominio}
        try
        {
            var clientId = configuration["GlobalProducer:ClientId"];
            if (!string.IsNullOrWhiteSpace(clientId))
            {
                // Convert "neto-prueba" to "LibraryProducernetoprueba"
                var libraryName = "LibraryProducer" + clientId.Replace("-", "");
                
                // Try to load the assembly by name first
                try
                {
                    var libraryAssembly = Assembly.Load(libraryName);
                    if (!assembliesToSearch.Contains(libraryAssembly))
                    {
                        assembliesToSearch.Add(libraryAssembly);
                    }
                }
                catch
                {
                    // Try alternative: load from file path
                    var basePath = AppDomain.CurrentDomain.BaseDirectory;
                    var executingAssemblyLocation = Path.GetDirectoryName(Assembly.GetExecutingAssembly().Location);
                    
                    // Calculate the async-api-clone output directory path
                    // From ms-neto-simple-producer-dotnet-with-library, go up one level, then to async-api-clone/output
                    var asyncApiOutputPath = Path.Combine(
                        Path.GetDirectoryName(basePath) ?? basePath,
                        "async-api-clone",
                        "output",
                        $"library-producer-{clientId.Replace("_", "-")}"
                    );
                    
                    var possiblePaths = new List<string?>
                    {
                        // Standard locations
                        Path.Combine(basePath, $"{libraryName}.dll"),
                        Path.Combine(basePath, "bin", "Debug", "net8.0", $"{libraryName}.dll"),
                        Path.Combine(basePath, "bin", "Release", "net8.0", $"{libraryName}.dll"),
                        
                        // Executing assembly location
                        executingAssemblyLocation != null 
                            ? Path.Combine(executingAssemblyLocation, $"{libraryName}.dll")
                            : null,
                        executingAssemblyLocation != null
                            ? Path.Combine(executingAssemblyLocation, "bin", "Debug", "net8.0", $"{libraryName}.dll")
                            : null,
                        executingAssemblyLocation != null
                            ? Path.Combine(executingAssemblyLocation, "bin", "Release", "net8.0", $"{libraryName}.dll")
                            : null,
                        
                        // Async-api-clone output directory (most likely location for generated libraries)
                        Path.Combine(asyncApiOutputPath, "bin", "Debug", "net8.0", $"{libraryName}.dll"),
                        Path.Combine(asyncApiOutputPath, "bin", "Release", "net8.0", $"{libraryName}.dll"),
                        Path.Combine(asyncApiOutputPath, $"{libraryName}.dll")
                    }.Where(p => p != null && File.Exists(p)).ToList();
                    
                    foreach (var path in possiblePaths)
                    {
                        if (path == null) continue;
                        try
                        {
                            var libraryAssembly = Assembly.LoadFrom(path);
                            if (!assembliesToSearch.Contains(libraryAssembly))
                            {
                                assembliesToSearch.Add(libraryAssembly);
                            }
                            break; // Successfully loaded, no need to try other paths
                        }
                        catch
                        {
                            // Continue to next path
                        }
                    }
                }
            }
        }
        catch
        {
            // Continue if can't load library assembly
        }
        
        // Remove duplicates
        var uniqueAssemblies = assembliesToSearch.Distinct().ToList();
        
        // Search for the autoconfig type in all assemblies
        // Try both camelCase and lowercase versions of the method name
        var methodNameLower = methodName.ToLower();
        Type? autoconfigType = null;
        MethodInfo? foundMethod = null;
        
        foreach (var asm in uniqueAssemblies)
        {
            try
            {
                // Search for methods that match either the camelCase or lowercase version
                var types = asm.GetTypes();
                foreach (var type in types)
                {
                    var methods = type.GetMethods(BindingFlags.Public | BindingFlags.Static);
                    foreach (var candidateMethod in methods)
                    {
                        // Check if method name matches (case-insensitive) and has the right signature
                        if ((candidateMethod.Name.Equals(methodName, StringComparison.OrdinalIgnoreCase) ||
                             candidateMethod.Name.ToLower().Equals(methodNameLower)) &&
                            candidateMethod.GetParameters().Length == 2 &&
                            candidateMethod.GetParameters()[0].ParameterType == typeof(IServiceCollection) &&
                            candidateMethod.GetParameters()[1].ParameterType == typeof(IConfiguration))
                        {
                            autoconfigType = type;
                            foundMethod = candidateMethod;
                            break;
                        }
                    }
                    if (autoconfigType != null)
                        break;
                }
                
                if (autoconfigType != null)
                {
                    break; // Found it!
                }
            }
            catch
            {
                // Skip assemblies that can't be inspected
                continue;
            }
        }

        if (autoconfigType == null || foundMethod == null)
        {
            // Try to find what methods are actually available for debugging
            var availableMethods = new List<string>();
            foreach (var asm in uniqueAssemblies.Take(10)) // Limit to first 10 to avoid too much output
            {
                try
                {
                    var types = asm.GetTypes()
                        .Where(t => t.Name.Contains("Autoconfig", StringComparison.OrdinalIgnoreCase));
                    foreach (var type in types)
                    {
                        var methods = type.GetMethods(BindingFlags.Public | BindingFlags.Static)
                            .Where(m => m.Name.Contains("Producer", StringComparison.OrdinalIgnoreCase));
                        availableMethods.AddRange(methods.Select(m => $"{type.FullName}.{m.Name}"));
                    }
                }
                catch { }
            }
            
            var availableMethodsStr = availableMethods.Any() 
                ? $"\nAvailable producer methods found: {string.Join(", ", availableMethods)}"
                : "\nNo producer autoconfig methods found in any assembly.";
            
            throw new InvalidOperationException(
                $"Autoconfiguration method '{methodName}' (or '{methodNameLower}') not found in any loaded assembly. " +
                $"Make sure the producer library package is installed and the ClientId '{configuration["GlobalProducer:ClientId"]}' matches the generated library. " +
                $"Searched {uniqueAssemblies.Count} assemblies.{availableMethodsStr}");
        }

        // Use the found method (already found in the search above)
        var method = foundMethod;
        if (method == null)
        {
            throw new InvalidOperationException($"Method '{methodName}' not found in type '{autoconfigType.FullName}'");
        }

        // Invoke the static method: Add{Unidad}{Dominio}Producer(services, configuration)
        var result = method.Invoke(null, new object[] { services, configuration });
        
        if (result is IServiceCollection resultServices)
        {
            return resultServices;
        }

        return services;
    }

    /// <summary>
    /// Loads a type by its full name using reflection
    /// </summary>
    public static Type? LoadType(string fullTypeName)
    {
        if (string.IsNullOrWhiteSpace(fullTypeName))
            return null;

        // Try to find the type in all loaded assemblies
        foreach (var assembly in AppDomain.CurrentDomain.GetAssemblies())
        {
            try
            {
                var type = assembly.GetType(fullTypeName);
                if (type != null)
                    return type;
            }
            catch
            {
                // Continue searching in other assemblies
            }
        }

        return null;
    }

    /// <summary>
    /// Generates a bean name from topic nombre and accion (matching async-api-clone generation)
    /// Format: {nombre}-{accion} in kebab-case
    /// Example: nombre="COMPRAS" + accion="add" = "compras-add"
    /// </summary>
    public static string GenerateBeanName(string nombre, string accion)
    {
        if (string.IsNullOrWhiteSpace(nombre) || string.IsNullOrWhiteSpace(accion))
        {
            throw new ArgumentException("Both nombre and accion must be provided");
        }

        // Convert to lowercase and replace spaces with hyphens
        var nombreKebab = nombre.ToLower().Replace(" ", "-");
        var accionKebab = accion.ToLower().Replace(" ", "-");
        
        return $"{nombreKebab}-{accionKebab}";
    }

    /// <summary>
    /// Finds a bean name by topic nombre and accion
    /// </summary>
    public static string? FindBeanByNameAndAction(IConfiguration configuration, string nombre, string accion)
    {
        var expectedBeanName = GenerateBeanName(nombre, accion);
        var allBeanNames = GetAllBeanNames(configuration);
        
        // Try exact match first
        if (allBeanNames.Contains(expectedBeanName))
        {
            return expectedBeanName;
        }

        // Try case-insensitive match
        var matchingBean = allBeanNames.FirstOrDefault(b => 
            string.Equals(b, expectedBeanName, StringComparison.OrdinalIgnoreCase));
        
        return matchingBean;
    }
}


using Microsoft.AspNetCore.Builder;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using ms_neto_simple_producer_dotnet.Services;
using ms_neto_simple_producer_dotnet.Handlers;
using ms_neto_simple_producer_dotnet.DAO;
using Gs.Ftt.Producer.Configuration;
using System.Reflection;
using System.IO;

var builder = WebApplication.CreateBuilder(args);

// Configure logging
builder.Services.AddLogging(logging =>
{
    logging.AddConsole();
    logging.SetMinimumLevel(LogLevel.Information);
    logging.AddConfiguration(builder.Configuration.GetSection("GlobalProducer:Logging"));
});

// ============================================
// FORZAR CARGA DEL ENSAMBLADO ANTES DE REGISTRAR SERVICIOS
// ============================================
var logger = LoggerFactory.Create(b => b.AddConsole()).CreateLogger("Program");

try
{
    // Obtener el ClientId de la configuración
    var clientId = builder.Configuration["GlobalProducer:ClientId"];
    if (!string.IsNullOrWhiteSpace(clientId))
    {
        // Construir el nombre del ensamblado: "italika-prueba" -> "LibraryProduceritalikaprueba"
        var assemblyName = "LibraryProducer" + clientId.Replace("-", "");
        logger.LogInformation("🔍 Intentando cargar ensamblado: {AssemblyName}", assemblyName);
        
        Assembly? loadedAssembly = null;
        
        // Método 1: Intentar cargar por nombre
        try
        {
            loadedAssembly = Assembly.Load(assemblyName);
            logger.LogInformation("✅ Ensamblado cargado por nombre: {AssemblyName}", assemblyName);
        }
        catch (Exception ex)
        {
            logger.LogDebug(ex, "⚠️ No se pudo cargar el ensamblado por nombre, intentando desde rutas...");
            
            // Método 2: Intentar cargar desde rutas comunes
            var basePath = AppDomain.CurrentDomain.BaseDirectory;
            var executingPath = Path.GetDirectoryName(Assembly.GetExecutingAssembly().Location) ?? basePath;
            
            var possiblePaths = new List<string>
            {
                // Rutas estándar en el directorio de salida
                Path.Combine(basePath, $"{assemblyName}.dll"),
                Path.Combine(basePath, "bin", "Debug", "net8.0", $"{assemblyName}.dll"),
                Path.Combine(basePath, "bin", "Release", "net8.0", $"{assemblyName}.dll"),
                
                // Rutas relativas al ensamblado en ejecución
                Path.Combine(executingPath, $"{assemblyName}.dll"),
                Path.Combine(executingPath, "bin", "Debug", "net8.0", $"{assemblyName}.dll"),
                Path.Combine(executingPath, "bin", "Release", "net8.0", $"{assemblyName}.dll"),
                
                // Rutas desde async-api-clone output
                Path.Combine(
                    Path.GetDirectoryName(basePath) ?? basePath,
                    "async-api-clone", "output",
                    $"library-producer-{clientId.Replace("_", "-")}",
                    "bin", "Debug", "net8.0", $"{assemblyName}.dll"
                ),
                Path.Combine(
                    Path.GetDirectoryName(basePath) ?? basePath,
                    "async-api-clone", "output",
                    $"library-producer-{clientId.Replace("_", "-")}",
                    "bin", "Release", "net8.0", $"{assemblyName}.dll"
                ),
                
                // Rutas desde installer
                Path.Combine(
                    Path.GetDirectoryName(basePath) ?? basePath,
                    "installer-italika-prueba",
                    $"{assemblyName}.dll"
                ),
                Path.Combine(
                    Path.GetDirectoryName(basePath) ?? basePath,
                    "installer-italika-prueba",
                    "bin", "Debug", "net8.0", $"{assemblyName}.dll"
                ),
                Path.Combine(
                    Path.GetDirectoryName(basePath) ?? basePath,
                    "installer-italika-prueba",
                    "bin", "Release", "net8.0", $"{assemblyName}.dll"
                ),
            };
            
            foreach (var path in possiblePaths)
            {
                if (File.Exists(path))
                {
                    try
                    {
                        loadedAssembly = Assembly.LoadFrom(path);
                        logger.LogInformation("✅ Ensamblado cargado desde: {Path}", path);
                        logger.LogInformation("   Assembly FullName: {FullName}", loadedAssembly.FullName);
                        break;
                    }
                    catch (Exception ex2)
                    {
                        logger.LogDebug(ex2, "⚠️ No se pudo cargar desde: {Path}", path);
                    }
                }
            }
        }
        
        // Método 3: Intentar cargar desde ensamblados referenciados
        if (loadedAssembly == null)
        {
            try
            {
                var entryAssembly = Assembly.GetExecutingAssembly();
                foreach (var referencedAssemblyName in entryAssembly.GetReferencedAssemblies())
                {
                    if (referencedAssemblyName.Name?.Contains(assemblyName) == true ||
                        referencedAssemblyName.Name?.Contains("italika") == true)
                    {
                        try
                        {
                            loadedAssembly = Assembly.Load(referencedAssemblyName);
                            logger.LogInformation("✅ Ensamblado cargado desde referencia: {AssemblyName}", referencedAssemblyName.FullName);
                            break;
                        }
                        catch { }
                    }
                }
            }
            catch (Exception ex)
            {
                logger.LogDebug(ex, "⚠️ Error al buscar en ensamblados referenciados");
            }
        }
        
        if (loadedAssembly == null)
        {
            logger.LogWarning("⚠️ No se pudo cargar el ensamblado {AssemblyName}. El tipo puede no estar disponible.", assemblyName);
            logger.LogWarning("💡 Asegúrate de que:");
            logger.LogWarning("   1. El proyecto está compilado: dotnet build");
            logger.LogWarning("   2. El ensamblado está en el directorio de salida");
            logger.LogWarning("   3. La referencia al proyecto está correcta en el .csproj");
        }
        else
        {
            // Verificar que el tipo existe en el ensamblado
            var typeName = builder.Configuration["GlobalProducer:Beans:compras-add:ValueClass"];
            if (!string.IsNullOrWhiteSpace(typeName))
            {
                var type = loadedAssembly.GetType(typeName);
                if (type != null)
                {
                    logger.LogInformation("✅ Tipo encontrado en el ensamblado: {TypeName}", typeName);
                }
                else
                {
                    logger.LogWarning("⚠️ Tipo {TypeName} no encontrado en el ensamblado {AssemblyName}", typeName, assemblyName);
                    logger.LogInformation("📋 Tipos disponibles en el ensamblado:");
                    try
                    {
                        var types = loadedAssembly.GetTypes().Where(t => t.IsPublic && !t.IsAbstract).Take(10);
                        foreach (var t in types)
                        {
                            logger.LogInformation("   - {TypeName}", t.FullName);
                        }
                    }
                    catch { }
                }
            }
        }
    }
}
catch (Exception ex)
{
    logger.LogWarning(ex, "⚠️ Error al intentar cargar el ensamblado. Continuando...");
}

// Add services to the container.
builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// Add the generated producer library services dynamically
// This will automatically register all producers in the registry based on appsettings.json
// The method name is determined from GlobalProducer:ClientId (e.g., "italika-prueba" -> AddItalikaPruebaProducer)
// This also registers SecureProducerRegistry as a singleton, so it can be injected directly
try
{
    // Invoke the autoconfig method - it will search all loaded and referenced assemblies
    ProducerConfigurationHelper.InvokeAutoconfigMethod(
        builder.Services,
        builder.Configuration);
}
catch (Exception ex)
{
    logger.LogError(ex, "Error configuring producer library. Make sure appsettings.json has GlobalProducer:ClientId configured correctly.");
    throw;
}

// Register DAO
builder.Services.AddSingleton<DaoExample>();

// Register handlers
builder.Services.AddSingleton<SuccessHandler>();
builder.Services.AddSingleton<ExceptionHandler>();

// Register Kafka producer service
builder.Services.AddSingleton<IProducerService, KafkaProducerService>();

// Register Kafka consumer service
builder.Services.AddScoped<IKafkaConsumerService, KafkaConsumerService>();

var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseHttpsRedirection();
app.UseAuthorization();
app.MapControllers();

app.Run();
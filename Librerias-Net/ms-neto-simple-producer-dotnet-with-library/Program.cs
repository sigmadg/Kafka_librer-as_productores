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
        // Construir el nombre del ensamblado: "sergio-prueba" -> "LibraryProducersergioprueba"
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
            logger.LogWarning(ex, "⚠️ No se pudo cargar el ensamblado por nombre, intentando desde rutas...");
            
            // Método 2: Intentar cargar desde rutas comunes
            var basePath = AppDomain.CurrentDomain.BaseDirectory;
            var executingPath = Path.GetDirectoryName(Assembly.GetExecutingAssembly().Location) ?? basePath;
            var projectPath = Directory.GetCurrentDirectory();
            
            logger.LogInformation("📁 Buscando en rutas: BasePath={BasePath}, ExecutingPath={ExecutingPath}, ProjectPath={ProjectPath}", 
                basePath, executingPath, projectPath);
            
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
                
                // Rutas desde el directorio del proyecto
                Path.Combine(projectPath, $"{assemblyName}.dll"),
                Path.Combine(projectPath, "bin", "Debug", "net8.0", $"{assemblyName}.dll"),
                Path.Combine(projectPath, "bin", "Release", "net8.0", $"{assemblyName}.dll"),
                
                // Rutas desde async-api-clone output (rutas absolutas)
                Path.Combine(projectPath, "..", "async-api-clone", "output",
                    $"library-producer-{clientId.Replace("_", "-")}",
                    "bin", "Debug", "net8.0", $"{assemblyName}.dll"),
                Path.Combine(projectPath, "..", "async-api-clone", "output",
                    $"library-producer-{clientId.Replace("_", "-")}",
                    "bin", "Release", "net8.0", $"{assemblyName}.dll"),
                
                // Rutas desde installer
                Path.Combine(projectPath, "installer-sergio-prueba", $"{assemblyName}.dll"),
                Path.Combine(projectPath, "installer-sergio-prueba", "bin", "Debug", "net8.0", $"{assemblyName}.dll"),
                Path.Combine(projectPath, "installer-sergio-prueba", "bin", "Release", "net8.0", $"{assemblyName}.dll"),
            };
            
            foreach (var path in possiblePaths)
            {
                var fullPath = Path.GetFullPath(path);
                logger.LogInformation("🔍 Verificando ruta: {Path}", fullPath);
                
                if (File.Exists(fullPath))
                {
                    try
                    {
                        loadedAssembly = Assembly.LoadFrom(fullPath);
                        logger.LogInformation("✅ Ensamblado cargado desde: {Path}", fullPath);
                        logger.LogInformation("   Assembly FullName: {FullName}", loadedAssembly.FullName);
                        
                        // IMPORTANTE: Forzar que el ensamblado esté disponible en el AppDomain
                        // Esto asegura que LoadType pueda encontrarlo más tarde
                        AppDomain.CurrentDomain.Load(loadedAssembly.GetName());
                        logger.LogInformation("✅ Ensamblado registrado en AppDomain");
                        break;
                    }
                    catch (Exception ex2)
                    {
                        logger.LogWarning(ex2, "⚠️ No se pudo cargar desde: {Path}", fullPath);
                    }
                }
                else
                {
                    logger.LogDebug("   ❌ No existe: {Path}", fullPath);
                }
            }
        }
        
        // Método 3: Intentar cargar desde ensamblados referenciados
        if (loadedAssembly == null)
        {
            try
            {
                logger.LogInformation("🔍 Buscando en ensamblados referenciados...");
                var entryAssembly = Assembly.GetExecutingAssembly();
                foreach (var referencedAssemblyName in entryAssembly.GetReferencedAssemblies())
                {
                    logger.LogDebug("   Verificando: {AssemblyName}", referencedAssemblyName.FullName);
                    if (referencedAssemblyName.Name?.Contains(assemblyName) == true ||
                        referencedAssemblyName.Name?.Contains("sergio") == true ||
                        referencedAssemblyName.Name?.Equals(assemblyName, StringComparison.OrdinalIgnoreCase) == true)
                    {
                        try
                        {
                            loadedAssembly = Assembly.Load(referencedAssemblyName);
                            logger.LogInformation("✅ Ensamblado cargado desde referencia: {AssemblyName}", referencedAssemblyName.FullName);
                            break;
                        }
                        catch (Exception ex3)
                        {
                            logger.LogDebug(ex3, "   ⚠️ Error al cargar: {AssemblyName}", referencedAssemblyName.FullName);
                        }
                    }
                }
            }
            catch (Exception ex)
            {
                logger.LogWarning(ex, "⚠️ Error al buscar en ensamblados referenciados");
            }
        }
        
        if (loadedAssembly == null)
        {
            logger.LogError("❌ No se pudo cargar el ensamblado {AssemblyName}. El tipo puede no estar disponible.", assemblyName);
            logger.LogError("💡 Asegúrate de que:");
            logger.LogError("   1. El proyecto está compilado: dotnet build --configuration Release");
            logger.LogError("   2. El DLL está en bin/Release/net8.0/");
            logger.LogError("   3. La referencia al proyecto está correcta en el .csproj");
        }
        else
        {
            // Verificar que el tipo existe en el ensamblado
            var typeName = builder.Configuration["GlobalProducer:Beans:compras-add:ValueClass"];
            if (!string.IsNullOrWhiteSpace(typeName))
            {
                logger.LogInformation("🔍 Buscando tipo: {TypeName}", typeName);
                var type = loadedAssembly.GetType(typeName);
                if (type != null)
                {
                    logger.LogInformation("✅ Tipo encontrado en el ensamblado: {TypeName}", typeName);
                }
                else
                {
                    logger.LogWarning("⚠️ Tipo {TypeName} no encontrado en el ensamblado {AssemblyName}", typeName, assemblyName);
                    logger.LogInformation("📋 Buscando todos los tipos en el ensamblado...");
                    try
                    {
                        var allTypes = loadedAssembly.GetTypes();
                        logger.LogInformation("   Total de tipos en el ensamblado: {Count}", allTypes.Length);
                        
                        var matchingTypes = allTypes.Where(t => 
                            t.Name == "ComprasAdd" || 
                            t.FullName?.Contains("sergio") == true ||
                            t.FullName?.Contains("compras") == true
                        ).Take(10);
                        
                        logger.LogInformation("   Tipos relacionados encontrados:");
                        foreach (var t in matchingTypes)
                        {
                            logger.LogInformation("   - {TypeName} (Namespace: {Namespace})", t.FullName, t.Namespace);
                        }
                    }
                    catch (Exception ex)
                    {
                        logger.LogWarning(ex, "   Error al listar tipos del ensamblado");
                    }
                }
            }
        }
    }
}
catch (Exception ex)
{
    logger.LogError(ex, "❌ Error al intentar cargar el ensamblado. Continuando...");
}






// Add services to the container.
builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// Add the generated producer library services dynamically
// This will automatically register all producers in the registry based on appsettings.json
// The method name is determined from GlobalProducer:ClientId (e.g., "sergio-prueba" -> AddSergioPruebaProducer)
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
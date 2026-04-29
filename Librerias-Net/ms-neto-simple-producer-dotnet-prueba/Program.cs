using Microsoft.AspNetCore.Builder;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using ms_neto_simple_producer_dotnet.Services;
using ms_neto_simple_producer_dotnet.Handlers;
using ms_neto_simple_producer_dotnet.DAO;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container.
builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// Configure logging
builder.Services.AddLogging(logging =>
{
    logging.AddConsole();
    logging.SetMinimumLevel(LogLevel.Information);
});

// Register configuration
builder.Services.Configure<KafkaProducerConfig>(
    builder.Configuration.GetSection("GlobalProducer"));

// Register DAO
builder.Services.AddSingleton<DaoExample>();

// Register handlers
builder.Services.AddSingleton<SuccessHandler>();
builder.Services.AddSingleton<ExceptionHandler>();

// Register Kafka producer services
builder.Services.AddSingleton<IVentasAddService, VentasAddService>();
builder.Services.AddSingleton<IComprasAddService, ComprasAddService>();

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


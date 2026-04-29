# ms-neto-simple-producer-dotnet

Clonación del proyecto Java `ms-neto-simple-producer-jdk-21` a .NET 8.0

## Descripción

Este es un microservicio simple de productor de Kafka desarrollado en ASP.NET Core que permite enviar mensajes a temas de Kafka. Es la versión .NET del proyecto Java original.

## Requisitos

- .NET SDK 8.0 o superior
- Apache Kafka (local o remoto)
- Opcional: Certificados SSL si se usa seguridad

## Estructura del Proyecto

```
ms-neto-simple-producer-dotnet/
├── Controllers/
│   └── AdminController.cs          # Controlador REST con endpoint /ventas-add
├── DTO/
│   ├── MensajeDto.cs               # DTO para mensajes
│   ├── ResultadoDto.cs             # DTO para respuestas
│   └── VentasAdd.cs                # Modelo de datos para ventas
├── Services/
│   ├── IVentasAddService.cs        # Interfaz del servicio
│   ├── VentasAddService.cs         # Implementación del servicio Kafka
│   └── KafkaProducerConfig.cs      # Configuración de Kafka
├── Handlers/
│   ├── SuccessHandler.cs           # Manejador de éxito
│   └── ExceptionHandler.cs         # Manejador de errores
├── DAO/
│   └── DaoExample.cs               # DAO de ejemplo para logging
├── Properties/
│   └── launchSettings.json         # Configuración de lanzamiento
├── appsettings.json                # Configuración de la aplicación
├── appsettings.Development.json   # Configuración de desarrollo
├── Program.cs                      # Punto de entrada de la aplicación
└── ms-neto-simple-producer-dotnet.csproj  # Archivo de proyecto

```

## Instalación

1. Instalar .NET SDK 8.0:
```bash
# Ubuntu/Debian
sudo apt install dotnet-sdk-8.0

# O usando snap
sudo snap install dotnet-sdk --classic
```

2. Restaurar dependencias:
```bash
cd ms-neto-simple-producer-dotnet
dotnet restore
```

3. Compilar el proyecto:
```bash
dotnet build
```

## Configuración

Edita el archivo `appsettings.json` para configurar tu conexión a Kafka:

```json
{
  "GlobalProducer": {
    "BootstrapServers": "localhost:9093",
    "EnabledBeans": "ventas-add",
    "Secure": false,
    "SecurityProtocol": "SSL",
    "SslTruststoreLocation": "/path/to/truststore.jks",
    "SslTruststorePassword": "password",
    "SslKeystoreLocation": "/path/to/keystore.jks",
    "SslKeystorePassword": "password",
    "SslKeyPassword": "password"
  }
}
```

## Ejecución

```bash
dotnet run
```

La aplicación se ejecutará en `http://localhost:8090` y la documentación Swagger estará disponible en `http://localhost:8090/swagger`.

## Uso

### Endpoint: POST /api/Admin/ventas-add

Envía un mensaje de ventas a Kafka.

**Request Body:**
```json
{
  "id": "123",
  "operacion": {
    "tipo": "VENTA",
    "fecha": "2024-01-01T00:00:00Z",
    "descripcion": "Venta de ejemplo"
  },
  "datos": {
    "monto": 1000.00,
    "cliente": "Cliente Ejemplo"
  }
}
```

**Response:**
```json
{
  "folio": "550e8400-e29b-41d4-a716-446655440000",
  "mensaje": "Operacion Exitosa."
}
```

### Ejemplo con cURL:

```bash
curl -X POST http://localhost:8090/api/Admin/ventas-add \
  -H "Content-Type: application/json" \
  -d '{
    "id": "123",
    "operacion": {
      "tipo": "VENTA",
      "fecha": "2024-01-01T00:00:00Z",
      "descripcion": "Venta de ejemplo"
    }
  }'
```

## Características

- ✅ API REST con ASP.NET Core
- ✅ Integración con Apache Kafka usando Confluent.Kafka
- ✅ Soporte para SSL/TLS
- ✅ Manejo de errores y logging
- ✅ Documentación Swagger automática
- ✅ Inyección de dependencias
- ✅ Configuración mediante appsettings.json

## Dependencias Principales

- `Microsoft.NET.Sdk.Web` - Framework web ASP.NET Core
- `Confluent.Kafka` (2.3.0) - Cliente de Kafka para .NET
- `Swashbuckle.AspNetCore` (6.5.0) - Documentación Swagger

## Notas

- El proyecto está configurado para usar el puerto 8090 (igual que el proyecto Java original)
- Los handlers de éxito y error están implementados pero pueden necesitar integración adicional según tus necesidades
- La configuración SSL puede requerir ajustes dependiendo de tu entorno de Kafka

## Comparación con el Proyecto Java Original

| Característica | Java (Spring Boot) | .NET (ASP.NET Core) |
|---------------|-------------------|---------------------|
| Framework | Spring Boot 3.2.1 | ASP.NET Core 8.0 |
| Cliente Kafka | library-producer-neto-tiendas-sion-cloud | Confluent.Kafka |
| Puerto | 8090 | 8090 |
| Configuración | application.properties | appsettings.json |
| Inyección de Dependencias | Spring DI | ASP.NET Core DI |

## Licencia

Este proyecto es una clonación del proyecto Java original.


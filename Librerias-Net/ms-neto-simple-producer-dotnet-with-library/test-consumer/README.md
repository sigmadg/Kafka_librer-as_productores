# Consumer de Prueba

Este es un proyecto de consola .NET para probar las librerías consumer generadas.

## Configuración

1. **Ajustar la referencia al proyecto**: Edita `TestConsumer.csproj` y ajusta la ruta a tu librería consumer:
   ```xml
   <ProjectReference Include="../output/library-consumer-*/LibraryConsumer*.csproj" />
   ```

2. **Configurar appsettings.json**: Ajusta los siguientes valores:
   - `BootstrapServers`: Dirección de tus brokers de Kafka
   - `SecurityTopic`: Tópico de seguridad para las claves
   - `TaskKeyApplicationId`: ID de la aplicación
   - `Beans`: Configuración de los tópicos a consumir

## Ejecución

```bash
cd test-consumer
dotnet restore
dotnet run
```

## Logs

El consumer mostrará logs detallados sobre:
- ✅ Configuración del consumer
- 📌 Tópicos configurados
- 📡 Conexión a Kafka
- 📨 Mensajes recibidos
- ⚠️ Errores si los hay

## Detener el Consumer

Presiona `Ctrl+C` para detener el consumer de forma segura.


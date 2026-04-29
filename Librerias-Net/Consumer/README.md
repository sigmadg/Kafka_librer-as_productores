# Consumer para TP-SERGIO-PRUEBA-V1-COMPRAS-ADD

Este es un consumer de Kafka para testear los mensajes recibidos del tópico `TP-SERGIO-PRUEBA-V1-COMPRAS-ADD`.

## Requisitos

- .NET 8.0 SDK
- Kafka broker ejecutándose (por defecto en `localhost:9092`)

## Configuración

Edita el archivo `appsettings.json` para configurar:

### Configuración Básica

- `BootstrapServers`: Dirección del broker de Kafka (por defecto: `localhost:9092`)
- `Topic`: Nombre del tópico (por defecto: `TP-SERGIO-PRUEBA-V1-COMPRAS-ADD`)
- `GroupId`: ID del grupo de consumidores
- `AutoOffsetReset`: Comportamiento cuando no hay offset guardado (`earliest` o `latest`)
- `EnableAutoCommit`: Habilitar commit automático de offsets (por defecto: `true`)
- `SessionTimeoutMs`: Timeout de sesión en milisegundos (por defecto: `30000`)
- `HeartbeatIntervalMs`: Intervalo de heartbeat en milisegundos (por defecto: `10000`)

### Configuración de Seguridad

- `SecurityProtocol`: Protocolo de seguridad (`Plaintext`, `Ssl`, `SaslPlaintext`, `SaslSsl`)
  - Por defecto: `Plaintext` (sin seguridad)
  
Si usas SSL, configura en `Ssl`:
- `CaLocation`: Ruta al certificado CA
- `CertificateLocation`: Ruta al certificado del cliente
- `KeyLocation`: Ruta a la clave privada
- `KeyPassword`: Contraseña de la clave privada (opcional)

Si usas SASL, configura en `Sasl`:
- `Mechanism`: Mecanismo SASL (`Plain`, `ScramSha256`, `ScramSha512`)
- `Username`: Usuario SASL
- `Password`: Contraseña SASL

## Compilación

```bash
dotnet build
```

## Ejecución

```bash
dotnet run
```

O desde el directorio de salida:

```bash
cd bin/Debug/net8.0
./Consumer
```

## Características

- ✅ Consume mensajes del tópico configurado
- ✅ Muestra información detallada de cada mensaje (key, partition, offset, timestamp)
- ✅ Formatea automáticamente JSON anidado
- ✅ Manejo de errores y reconexión automática
- ✅ Interfaz visual mejorada con colores
- ✅ Detención segura con Ctrl+C

## Salida

El consumer mostrará:
- Información de configuración al iniciar
- Verificación de conectividad con el broker
- Detalles de las particiones asignadas
- Cada mensaje recibido con formato visual mejorado
- Resumen al finalizar

## Solución de Problemas

### Error: "Disconnected while requesting ApiVersion"

Este error indica que no se puede conectar al broker de Kafka. Posibles soluciones:

1. **Verifica que Kafka esté ejecutándose:**
   ```bash
   # Verifica si Kafka está corriendo
   ps aux | grep kafka
   # O verifica los puertos
   netstat -tuln | grep 9092
   ```

2. **Verifica la configuración de SecurityProtocol:**
   - Si tu Kafka no usa SSL, asegúrate de que `SecurityProtocol` esté en `Plaintext`
   - Si tu Kafka usa SSL, configura `SecurityProtocol` a `Ssl` o `SaslSsl` y proporciona los certificados

3. **Verifica la dirección y puerto:**
   - Confirma que `BootstrapServers` apunte a la dirección correcta
   - El puerto por defecto es `9092` para Plaintext, `9093` para SSL

4. **Verifica que el tópico exista:**
   ```bash
   # Lista los tópicos disponibles
   kafka-topics.sh --list --bootstrap-server localhost:9092
   ```

### Error: "No hay partitions asignadas"

Esto puede indicar:
- El tópico no existe (crea el tópico primero)
- El consumer aún está en proceso de asignación (espera unos segundos)
- Problemas de conexión con el broker

El consumer continuará intentando conectarse automáticamente.


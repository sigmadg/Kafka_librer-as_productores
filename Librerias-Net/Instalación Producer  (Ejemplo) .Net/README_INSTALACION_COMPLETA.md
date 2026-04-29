# 📚 Guía Completa de Instalación - Producer y Consumer .NET

Esta guía te llevará paso a paso para instalar y ejecutar un **Producer** y un **Consumer** genérico utilizando librerías generadas desde async-api-clone.

---

## 📋 Tabla de Contenidos

1. [Prerrequisitos](#prerrequisitos)
2. [Paso 1: Generar la Librería](#paso-1-generar-la-librería)
3. [Paso 2: Descargar e Instalar la Librería en el Producer](#paso-2-descargar-e-instalar-la-librería-en-el-producer)
4. [Paso 3: Compilar el Proyecto](#paso-3-compilar-el-proyecto)
5. [Paso 4: Ejecutar el Producer](#paso-4-ejecutar-el-producer)
6. [Paso 5: Configurar y Ejecutar el Consumer](#paso-5-configurar-y-ejecutar-el-consumer)
7. [Paso 6: Probar con Postman](#paso-6-probar-con-postman)
8. [Solución de Problemas](#solución-de-problemas)

---

## 🔧 Prerrequisitos

Antes de comenzar, asegúrate de tener instalado:

- ✅ **Python 3.10+** con entorno virtual
- ✅ **.NET SDK 6.0+** o superior
- ✅ **Postman** (para probar las peticiones)
- ✅ **Kafka** configurado y ejecutándose
- ✅ Acceso al proyecto **async-api-clone**

---

## 📦 Paso 1: Generar la Librería

### 1.1 Activar el Entorno Virtual de Python

Navega al directorio de `async-api-clone` y activa el entorno virtual:

```bash
cd /ruta/a/async-api-clone
source venv/bin/activate
```

**Ejemplo de salida esperada:**
```
(venv) usuario@maquina:~/async-api-clone$
```

### 1.2 Compilar para Generar la Librería

Ejecuta el comando para generar la librería. Este proceso compilará el proyecto y generará un archivo ZIP con la librería lista para instalar.

**Ejemplo de comando:**
```bash
python app.py
# O el comando específico que uses para generar la librería
```

**Ejemplo de salida esperada:**
```
✅ Librería generada exitosamente
📦 Archivo: installer-sergio-prueba.zip
📁 Ubicación: output/installer-sergio-prueba.zip
```

### 1.3 Descargar la Librería

Una vez generada, descarga el archivo ZIP desde la carpeta `output/` del proyecto `async-api-clone`.

**Ejemplo:**
```bash
# Si estás en async-api-clone
ls -lh output/installer-*.zip
```

---

## 🚀 Paso 2: Descargar e Instalar la Librería en el Producer

### 2.1 Colocar la Librería en el Directorio Raíz del Producer

Copia el archivo ZIP descargado al directorio raíz de tu proyecto Producer.

**Ejemplo:**
```bash
# Desde el directorio del producer
cd /ruta/a/ms-neto-simple-producer-dotnet-prueba

# Copiar el ZIP (ajusta la ruta según tu caso)
cp /ruta/a/async-api-clone/output/installer-sergio-prueba.zip .
```

**Estructura esperada:**
```
ms-neto-simple-producer-dotnet-prueba/
├── installer-sergio-prueba.zip  ← Aquí debe estar el ZIP
├── appsettings.json
├── Program.cs
├── Controllers/
└── Services/
```

### 2.2 Extraer el ZIP

Extrae el contenido del archivo ZIP:

```bash
unzip installer-sergio-prueba.zip
```

**Ejemplo de salida:**
```
Archive:  installer-sergio-prueba.zip
   creating: installer-sergio-prueba/
   creating: installer-sergio-prueba/library/
   ...
```

### 2.3 Dar Permisos de Ejecución al Script de Instalación

```bash
chmod +x installer-sergio-prueba/install.sh
```

**Verificación:**
```bash
ls -l installer-sergio-prueba/install.sh
# Debe mostrar: -rwxr-xr-x ... install.sh
```

### 2.4 Ejecutar el Script de Instalación

```bash
./installer-sergio-prueba/install.sh
```

**Ejemplo de salida esperada:**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
🚀 INSTALADOR DE LIBRERÍA .NET
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

✅ Verificando prerrequisitos...
✅ Copiando archivos...
✅ Actualizando referencias...
✅ Instalación completada exitosamente
```

**⚠️ Nota:** Si el script muestra errores, revisa la sección [Solución de Problemas](#solución-de-problemas).

---

## 🔨 Paso 3: Compilar el Proyecto

### 3.1 Navegar a la Carpeta de Build

Después de que la instalación termine, ingresa a la carpeta de build:

```bash
cd installer-sergio-prueba/library/library-producer-sergio-prueba/Build
```

**Estructura esperada:**
```
installer-sergio-prueba/
└── library/
    └── library-producer-sergio-prueba/
        └── Build/
            └── build  ← Script de compilación
```

### 3.2 Dar Permisos al Script de Build

```bash
chmod +x build
```

### 3.3 Ejecutar el Script de Build

```bash
./build
```

**Ejemplo de salida esperada:**
```
🔨 Compilando proyecto...
✅ Restaurando paquetes NuGet...
✅ Compilación exitosa
```

**⚠️ Si aparece un error:**

El error más común es:
```
error: carácter extraño en línea X
error: etiqueta mal formada
```

**Solución:**
1. El script te indicará **qué archivo** tiene el problema
2. Abre ese archivo y busca la línea mencionada
3. Revisa caracteres especiales o etiquetas XML mal cerradas
4. Corrige el error y vuelve a ejecutar `./build`

**Ejemplo de corrección:**
```xml
<!-- ❌ Incorrecto -->
<PropertyGroup>
    <TargetFramework>net6.0</TargetFramework>
    <!-- Falta cerrar -->
</PropertyGroup>

<!-- ✅ Correcto -->
<PropertyGroup>
    <TargetFramework>net6.0</TargetFramework>
</PropertyGroup>
```

---

## ▶️ Paso 4: Ejecutar el Producer

### 4.1 Navegar a la Carpeta de Instalación

```bash
cd /ruta/a/ms-neto-simple-producer-dotnet-prueba/installer-sergio-prueba/library/library-producer-sergio-prueba
```

### 4.2 Dar Permisos a los Scripts de Ejecución

```bash
chmod +x run start
```

### 4.3 Ejecutar los Scripts en Orden

**Primero ejecuta `start`:**
```bash
./start
```

**Ejemplo de salida:**
```
🚀 Iniciando servicios...
✅ Servicios iniciados correctamente
```

**Luego ejecuta `run`:**
```bash
./run
```

**Ejemplo de salida:**
```
info: Microsoft.Hosting.Lifetime[0]
      Now listening on: http://localhost:5000
info: Microsoft.Hosting.Lifetime[0]
      Application started. Press Ctrl+C to shut down.
```

**✅ El Producer está ahora ejecutándose y escuchando en `http://localhost:5000`**

---

## 👂 Paso 5: Configurar y Ejecutar el Consumer

### 5.1 Configurar appsettings.json del Consumer

Abre el archivo `appsettings.json` del Consumer y verifica la configuración:

```json
{
  "Kafka": {
    "BootstrapServers": "localhost:9092",
    "GroupId": "consumer-group-sergio-prueba-compras-add",
    "Topics": [
      "TP-SERGIO-PRUEBA-V1-COMPRAS-ADD"
    ],
    "AutoOffsetReset": "Earliest"
  }
}
```

### 5.2 Ejecutar el Consumer

```bash
cd /ruta/a/Consumer
dotnet run
```

**Ejemplo de salida:**
```
info: Consumer.Program[0]
      🎧 Consumer iniciado
info: Consumer.Program[0]
      📡 Esperando mensajes del tópico: TP-SERGIO-PRUEBA-V1-COMPRAS-ADD
```

---

## 📮 Paso 6: Probar con Postman

### 6.1 Configurar la Petición en Postman

1. **Método:** `POST`
2. **URL:** `http://localhost:5000/compras-add`
3. **Headers:**
   ```
   Content-Type: application/json
   ```
4. **Body (raw JSON):**

```json
{
  "transaccion": {
    "id": "41548017-7cde-4ab6-b352-7359c1c61248",
    "fechaHora": "2024/09/1112:36:12",
    "nombre": "SERGIO-PRUEBA-V1-COMPRAS",
    "accion": "ADD",
    "fechaInicioProceso": "2024-01-15T11:16:29.584-UTC-6",
    "fechaFinProceso": "2024-01-15T11:16:30.016-UTC-6"
  },
  "operacion": {
    "idCompra": "202508271949558000",
    "idConciliacion": "202508271949558000",
    "idTipoOperacion": 9,
    "idTienda": 2384,
    "idIndicadorOperacion": 1,
    "numeroEmpleadoAutorizador": "1080954",
    "numeroEmpleadoCajero": "10090925",
    "fueraDeLinea": true,
    "fechaOperacion": "10/10/2025",
    "fechaRegistroCentral": "14/10/2025",
    "montoTotalCompra": "500.26",
    "ipTerminal": "192.168.1.100|CAJA(3)",
    "pagos": [
      {
        "idTipo": 1,
        "monto": "550.22",
        "referencia": "a12255225fd85621115155gs11",
        "numeroVales": 0,
        "importeRecibido": "600"
      }
    ],
    "articulos": [
      {
        "id": "77752246355335",
        "idTipoDescuento": 1,
        "codigoBarras": "7501055321234",
        "cantidad": 2,
        "costo": "15",
        "ieps": "0",
        "importeDescuento": "2",
        "iva": "16",
        "precio": "18"
      }
    ]
  }
}
```

### 6.2 Enviar la Petición

Haz clic en **Send** en Postman.

### 6.3 Verificar la Respuesta

**Respuesta esperada del Producer:**
```json
{
  "messageId": "msg-1234567890",
  "mensaje": "Operación Exitosa."
}
```

**Logs esperados en el Producer:**
```
info: 🔄 Detectado formato español, transformando al formato esperado...
info: ✅ Operation creada desde 'operacion' (español)
info: ✅ Transaction creada desde 'transaccion' (español)
info: 📤 Mensaje enviado a Kafka exitosamente
```

**Logs esperados en el Consumer:**
```
info: 📨 Mensaje recibido del tópico: TP-SERGIO-PRUEBA-V1-COMPRAS-ADD
info: 📦 Contenido: { ... }
```

---

## 🔧 Solución de Problemas

### Error: "install.sh: Permission denied"

**Solución:**
```bash
chmod +x installer-sergio-prueba/install.sh
```

### Error: ".csproj file not found"

**Causa:** El script no encuentra el archivo `.csproj` del proyecto.

**Solución:**
1. Verifica que el ZIP contenga el archivo `.csproj`
2. Verifica que estés ejecutando `install.sh` desde el directorio correcto
3. Revisa los logs del script para ver qué ruta está buscando

### Error: "carácter extraño" o "etiqueta mal formada" en Build

**Causa:** Error de sintaxis en un archivo `.csproj` o `.cs`.

**Solución:**
1. El script te indicará el archivo y la línea exacta
2. Abre el archivo mencionado
3. Busca caracteres especiales o etiquetas XML mal cerradas
4. Corrige y vuelve a ejecutar `./build`

### Error: "Kafka connection failed"

**Causa:** Kafka no está ejecutándose o la configuración es incorrecta.

**Solución:**
1. Verifica que Kafka esté ejecutándose:
   ```bash
   # Verificar procesos de Kafka
   ps aux | grep kafka
   ```
2. Verifica la configuración en `appsettings.json`:
   ```json
   "BootstrapServers": "localhost:9092"
   ```
3. Verifica que el tópico exista:
   ```bash
   kafka-topics.sh --list --bootstrap-server localhost:9092
   ```

### Error: "Consumer no recibe mensajes"

**Causa:** El consumer puede estar en un grupo diferente o el offset está mal configurado.

**Solución:**
1. Verifica que el `GroupId` del consumer sea único
2. Verifica que el tópico sea el correcto
3. Verifica que `AutoOffsetReset` esté configurado como `Earliest` para recibir todos los mensajes

### Error: "Operation es null" o "Transaction es null"

**Causa:** El formato del JSON no coincide con el esperado.

**Solución:**
1. Verifica que el JSON tenga las claves `operacion` y `transaccion` (español) o `operation` y `transaction` (inglés)
2. Verifica que los objetos no estén vacíos
3. Revisa los logs del Producer para ver qué formato detectó

---

## ✅ Checklist Final

Antes de considerar la instalación completa, verifica:

- [ ] ✅ Librería generada y descargada
- [ ] ✅ Librería extraída en el directorio raíz del Producer
- [ ] ✅ `install.sh` ejecutado sin errores
- [ ] ✅ `build` ejecutado sin errores
- [ ] ✅ `start` ejecutado correctamente
- [ ] ✅ `run` ejecutado y el Producer está escuchando
- [ ] ✅ Consumer configurado y ejecutándose
- [ ] ✅ Petición de Postman enviada exitosamente
- [ ] ✅ Mensaje recibido en el Consumer

---

## 📞 Soporte

Si encuentras problemas que no están cubiertos en esta guía:

1. Revisa los logs detallados del script de instalación
2. Verifica que todos los prerrequisitos estén instalados
3. Consulta la documentación del proyecto async-api-clone
4. Contacta al equipo de desarrollo

---

**🎉 ¡Felicitaciones! Has completado la instalación completa del Producer y Consumer.**


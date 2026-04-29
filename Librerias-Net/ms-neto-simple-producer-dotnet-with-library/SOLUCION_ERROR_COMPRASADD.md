# Solución: Error "Can't load type com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd"

## 🎉 ¡Proceso Automatizado!

**Desde ahora, solo necesitas ejecutar `build.sh` y `run.sh`**. El sistema:
- ✅ Genera automáticamente `ComprasAdd.cs` con `Operation` y `Transaction` si no existe
- ✅ Compila automáticamente la librería basándose en el `ClientId` de `appsettings.json`
- ✅ Copia automáticamente todas las librerías generadas al directorio de salida

## 📋 Descripción del Error

El error indica que la aplicación no puede cargar el tipo `ComprasAdd` desde el ensamblado `LibraryProducersergioprueba.dll`:

```
fail: Gs.Ftt.Producer.Configuration.SecureProducerHostedService[0]
      Error configuring secure producer bean compras-add: Can't load type com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd
```

## 🔍 Causas Posibles

1. **El archivo `ComprasAdd.cs` no se generó**: El modelo principal no existe en la librería generada
2. **El DLL no está en el directorio de salida**: El ensamblado no se copió correctamente
3. **El tipo no está compilado en el DLL**: El modelo existe pero no se compiló correctamente

## ✅ Solución Automática (Recomendada)

**Solo ejecuta:**
```bash
cd ms-neto-simple-producer-dotnet-with-library/scripts
./build.sh
./run.sh
```

El sistema automáticamente:
1. Detecta el `ClientId` desde `appsettings.json`
2. Compila la librería correspondiente
3. Copia todos los DLLs necesarios
4. Ejecuta la aplicación

## ✅ Solución Manual (Si la Automática Falla)

### Paso 1: Verificar que el archivo ComprasAdd.cs existe

```bash
# Verificar si existe el archivo ComprasAdd.cs
ls -la /home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba/src/com/gs/sergio/prueba/v1/model/compras/add/ComprasAdd.cs
```

**Si NO existe**, necesitas crearlo manualmente o regenerar la librería.

### Paso 2: Crear el archivo ComprasAdd.cs (si no existe)

El archivo debe estar en:
```
/home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba/src/com/gs/sergio/prueba/v1/model/compras/add/ComprasAdd.cs
```

**Contenido del archivo:**

```csharp
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.sergio.prueba.v1.model.compras.add
{
    /// <summary>
    /// Generated class from Avro schema: ComprasAdd
    /// </summary>
    public class ComprasAdd
    {
        /// <summary>
        /// Gets or sets the Operation
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("operation")]
        public com.gs.ftt.producer.Operation? Operation { get; set; }
        
        /// <summary>
        /// Gets or sets the Transaction
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("transaction")]
        public com.gs.ftt.producer.Transaction? Transaction { get; set; }
    }
}
```

### Paso 3: Verificar que Operation.cs y Transaction.cs existen

Asegúrate de que estos archivos existan en:
```
/home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba/src/com/gs/ftt/producer/Operation.cs
/home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba/src/com/gs/ftt/producer/Transaction.cs
```

### Paso 4: Compilar la librería

```bash
cd /home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba
dotnet build --configuration Release
```

### Paso 5: Verificar que el DLL se copió al proyecto principal

```bash
# Verificar que el DLL existe en el directorio de salida
ls -la /home/sigmadg/Documentos/librerias/Librerias-Net/ms-neto-simple-producer-dotnet-with-library/bin/Debug/net8.0/LibraryProducersergioprueba.dll
```

**Si NO existe**, el `Target` en el `.csproj` debería copiarlo automáticamente. Si no se copia, verifica:

1. Que el `ProjectReference` esté correcto en `ms-neto-simple-producer-dotnet.csproj`
2. Que el `Target CopyProducerLibraries` esté configurado correctamente

### Paso 6: Recompilar el proyecto principal

```bash
cd /home/sigmadg/Documentos/librerias/Librerias-Net/ms-neto-simple-producer-dotnet-with-library
dotnet clean
dotnet build --configuration Debug
```

### Paso 7: Verificar que el tipo está en el DLL

```bash
# Usar ildasm o dotnet para verificar tipos en el DLL
cd /home/sigmadg/Documentos/librerias/Librerias-Net/ms-neto-simple-producer-dotnet-with-library
dotnet run --no-build --project ms-neto-simple-producer-dotnet.csproj 2>&1 | grep -i "ComprasAdd\|Operation\|Transaction"
```

## 🔧 Solución Alternativa: Regenerar la Librería

Si el problema persiste, regenera la librería desde `async-api-clone`:

1. **Eliminar la librería existente** (opcional, para empezar limpio):
   ```bash
   rm -rf /home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba
   ```

2. **Regenerar la librería** usando Postman o el endpoint de `async-api-clone` con los datos correctos:
   - `asyncApiData.topicos.nombre`: "COMPRAS" (o "compras")
   - `asyncApiData.topicos.accion`: "add"
   - Esto generará automáticamente `ComprasAdd.cs` desde `nombre` + `accion` en camelCase

3. **Verificar que se generaron todos los archivos**:
   ```bash
   find /home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba/src -name "*.cs" | grep -E "(ComprasAdd|Operation|Transaction)"
   ```

## ⚠️ Error Secundario: Tópico de Seguridad

También hay un error sobre el tópico de seguridad:

```
fail: Gs.Ftt.Producer.Configuration.TaskKeyUpdater[0]
      Error in key updater task
      Confluent.Kafka.ConsumeException: Subscribed topic not available: TP-SEGURIDAD-V1-LLAVES-ADD
```

### Solución para el Tópico de Seguridad

**Opción 1: Crear el tópico** (si necesitas las llaves de seguridad):
```bash
# Asegúrate de que Kafka esté corriendo primero
./scripts/start-kafka.sh

# Crear el tópico de seguridad
kafka-topics.sh --create \
  --bootstrap-server localhost:9092 \
  --topic TP-SEGURIDAD-V1-LLAVES-ADD \
  --partitions 1 \
  --replication-factor 1

# Verificar que se creó
kafka-topics.sh --list --bootstrap-server localhost:9092 | grep SEGURIDAD
```

**Opción 2: Deshabilitar las llaves de seguridad** (recomendado para desarrollo):
Modifica `appsettings.json`:
```json
{
  "GlobalProducer": {
    "ConsumerKeysEnabled": false,
    "WaitKeyUpdater": false,
    ...
  }
}
```

**Comando rápido para deshabilitar:**
```bash
cd /home/sigmadg/Documentos/librerias/Librerias-Net/ms-neto-simple-producer-dotnet-with-library
sed -i 's/"ConsumerKeysEnabled": true/"ConsumerKeysEnabled": false/' appsettings.json
```

## 📝 Checklist de Verificación

- [ ] El archivo `ComprasAdd.cs` existe en la librería generada
- [ ] Los archivos `Operation.cs` y `Transaction.cs` existen en `com/gs/ftt/producer/`
- [ ] La librería se compiló correctamente (`dotnet build`)
- [ ] El DLL `LibraryProducersergioprueba.dll` está en `bin/Debug/net8.0/` o `bin/Release/net8.0/`
- [ ] El `ProjectReference` está correcto en `ms-neto-simple-producer-dotnet.csproj`
- [ ] El proyecto principal se compiló correctamente
- [ ] El tópico de seguridad está creado o está deshabilitado en la configuración

## 🚀 Comando Rápido para Verificar Todo

```bash
cd /home/sigmadg/Documentos/librerias/Librerias-Net/ms-neto-simple-producer-dotnet-with-library

# 1. Verificar archivos fuente
echo "📁 Verificando archivos fuente..."
echo "   ComprasAdd.cs:"
ls -lh ../async-api-clone/output/library-producer-sergio-prueba/src/com/gs/sergio/prueba/v1/model/compras/add/ComprasAdd.cs 2>/dev/null || echo "   ❌ No encontrado"
echo "   Operation.cs:"
ls -lh ../async-api-clone/output/library-producer-sergio-prueba/src/com/gs/ftt/producer/Operation.cs 2>/dev/null || echo "   ❌ No encontrado"
echo "   Transaction.cs:"
ls -lh ../async-api-clone/output/library-producer-sergio-prueba/src/com/gs/ftt/producer/Transaction.cs 2>/dev/null || echo "   ❌ No encontrado"

# 2. Compilar librería
echo ""
echo "🔨 Compilando librería..."
cd ../async-api-clone/output/library-producer-sergio-prueba
dotnet build --configuration Release

# 3. Compilar proyecto principal
echo ""
echo "🔨 Compilando proyecto principal..."
cd ../../ms-neto-simple-producer-dotnet-with-library
dotnet build --configuration Debug

# 4. Verificar DLL
echo ""
echo "📦 Verificando DLL..."
if [ -f "bin/Debug/net8.0/LibraryProducersergioprueba.dll" ]; then
    echo "   ✅ DLL encontrado: bin/Debug/net8.0/LibraryProducersergioprueba.dll"
    ls -lh bin/Debug/net8.0/LibraryProducersergioprueba.dll
else
    echo "   ❌ DLL no encontrado en bin/Debug/net8.0/"
    echo "   💡 Verifica que el Target CopyProducerLibraries esté funcionando"
fi

# 5. Verificar tipos en el DLL (requiere mono-devel)
echo ""
echo "🔍 Verificando tipos en el DLL..."
if command -v ildasm &> /dev/null; then
    ildasm bin/Debug/net8.0/LibraryProducersergioprueba.dll /text 2>/dev/null | grep -i "ComprasAdd\|Operation\|Transaction" | head -10 || echo "   ⚠️ No se pudieron extraer tipos (puede ser normal)"
else
    echo "   💡 Instala mono-devel para usar ildasm: sudo apt install mono-devel"
fi
```

## 🔄 Solución Completa en un Solo Comando

Si necesitas aplicar todas las correcciones de una vez:

```bash
cd /home/sigmadg/Documentos/librerias/Librerias-Net/ms-neto-simple-producer-dotnet-with-library

# 1. Crear ComprasAdd.cs si no existe
if [ ! -f "../async-api-clone/output/library-producer-sergio-prueba/src/com/gs/sergio/prueba/v1/model/compras/add/ComprasAdd.cs" ]; then
    echo "📝 Creando ComprasAdd.cs..."
    cat > "../async-api-clone/output/library-producer-sergio-prueba/src/com/gs/sergio/prueba/v1/model/compras/add/ComprasAdd.cs" << 'EOF'
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.sergio.prueba.v1.model.compras.add
{
    /// <summary>
    /// Generated class from Avro schema: ComprasAdd
    /// </summary>
    public class ComprasAdd
    {
        /// <summary>
        /// Gets or sets the Operation
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("operation")]
        public com.gs.ftt.producer.Operation? Operation { get; set; }
        
        /// <summary>
        /// Gets or sets the Transaction
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("transaction")]
        public com.gs.ftt.producer.Transaction? Transaction { get; set; }
    }
}
EOF
    echo "   ✅ ComprasAdd.cs creado"
fi

# 2. Deshabilitar llaves de seguridad
echo "🔧 Deshabilitando llaves de seguridad..."
sed -i 's/"ConsumerKeysEnabled": true/"ConsumerKeysEnabled": false/' appsettings.json
echo "   ✅ ConsumerKeysEnabled deshabilitado"

# 3. Compilar librería
echo "🔨 Compilando librería..."
cd ../async-api-clone/output/library-producer-sergio-prueba
dotnet build --configuration Release

# 4. Compilar proyecto principal
echo "🔨 Compilando proyecto principal..."
cd ../../ms-neto-simple-producer-dotnet-with-library
dotnet clean > /dev/null 2>&1
dotnet build --configuration Debug

echo ""
echo "✅ Proceso completado. Verifica los resultados arriba."
```

## 💡 Notas Importantes

1. **El nombre de la clase se genera desde `nombre` + `accion` en camelCase**:
   - `nombre`: "COMPRAS" → "Compras"
   - `accion`: "add" → "Add"
   - Resultado: `ComprasAdd`

2. **El namespace se genera desde la configuración**:
   - Formato: `com.gs.{unidad}.{dominio}.v{version}.model.{nombre}.{accion}`
   - Ejemplo: `com.gs.sergio.prueba.v1.model.compras.add`

3. **Los tipos anidados (`Operation` y `Transaction`) deben estar en `com.gs.ftt.producer`**:
   - Esto permite que sean reutilizados entre diferentes librerías

4. **El DLL debe estar en el directorio de salida** para que la aplicación pueda cargarlo en tiempo de ejecución.

## ✅ Solución Aplicada

Se han aplicado las siguientes correcciones:

1. ✅ **Archivo `ComprasAdd.cs` creado** en la librería generada
2. ✅ **Archivos `Operation.cs` y `Transaction.cs`** verificados y corregidos
3. ✅ **Llaves de seguridad deshabilitadas** en `appsettings.json` (`ConsumerKeysEnabled: false`)
4. ✅ **Librería compilada correctamente** en Release
5. ✅ **Proyecto principal compilado correctamente** en Debug

## 🧪 Probar la Solución

Después de aplicar todas las correcciones, ejecuta la aplicación:

```bash
cd /home/sigmadg/Documentos/librerias/Librerias-Net/ms-neto-simple-producer-dotnet-with-library
./scripts/run.sh
```

**Verifica en los logs que:**
- ✅ No aparece el error `Can't load type com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd`
- ✅ Aparece: `Total registered producers: 1 - compras-add`
- ✅ No aparece el error sobre `TP-SEGURIDAD-V1-LLAVES-ADD` (o aparece como warning, no error)

## 📚 Referencias

- Archivo de configuración: `appsettings.json`
- Código de carga de ensamblado: `Program.cs` (líneas 21-259)
- Librería generada: `/home/sigmadg/Documentos/librerias/Librerias-Net/async-api-clone/output/library-producer-sergio-prueba/`
- Documento de solución: `SOLUCION_ERROR_COMPRASADD.md` (este archivo)


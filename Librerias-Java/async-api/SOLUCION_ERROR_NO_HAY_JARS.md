# 🔧 Solución: Error "No hay jars en /tmp/installer"

## 📋 Problema

Al intentar generar el instalador, se recibe el error:
```json
{
    "details": "No hay jars en /tmp/installer",
    "message": "Error al generar instalador",
    "status": "error"
}
```

---

## 🔍 Causa del Problema

Este error ocurre cuando el proceso de generación del instalador no puede encontrar los archivos JAR en el directorio temporal `/tmp/installer`. Esto puede deberse a:

1. **El proyecto no se compiló correctamente** - Los JARs no se generaron en el directorio `target/`
2. **Los JARs no se copiaron** - El proceso de copia desde el directorio de salida falló
3. **Ruta de salida incorrecta** - La configuración `folders.output` no apunta al directorio correcto
4. **Nombre de la librería incorrecto** - El nombre generado no coincide con el directorio real

---

## ✅ Soluciones Aplicadas

### 1. Mejoras en Mensajes de Error

Se mejoraron los mensajes de error para incluir:
- ✅ Ruta esperada del JAR
- ✅ Directorio de salida configurado
- ✅ Contenido del directorio temporal
- ✅ Instrucciones para compilar manualmente

### 2. Validación Antes de Crear Instalador

Se agregó validación para verificar que los JARs se copiaron correctamente antes de intentar crear el instalador.

### 3. Mejor Manejo de Excepciones

Se mejoró el manejo de excepciones en cada paso del proceso para dar mensajes más claros.

---

## 🔧 Soluciones

### Solución 1: Verificar que el Proyecto se Compiló

El proyecto debe compilarse con Maven antes de generar el instalador. Verifica:

```bash
# Verificar que el proyecto existe
ls -la output/library-consumer-demo-test/  # o library-producer-demo-test

# Verificar que se compiló
ls -la output/library-consumer-demo-test/target/*.jar
```

Si no existe el JAR, compila el proyecto:

```bash
cd output/library-consumer-demo-test  # o library-producer-demo-test
mvn clean install
```

### Solución 2: Verificar la Configuración

Verifica que la configuración en `src/resources/config.yml` tenga la ruta correcta:

```yaml
folders:
  output: ./output  # Ruta donde se generan las librerías
```

**En Linux, verifica que la ruta sea accesible y tenga permisos de escritura.**

### Solución 3: Verificar el Nombre de la Librería

El nombre de la librería debe coincidir con:
- **Consumer:** `library-consumer-{unit}-{domain}`
- **Producer:** `library-producer-{unit}-{domain}`

Si usas `suffix`, el nombre será: `library-{type}-{unit}-{domain}-{suffix}`

### Solución 4: Compilar Manualmente

Si el proceso automático falla, puedes compilar manualmente:

```bash
# 1. Ir al directorio de la librería generada
cd output/library-consumer-demo-test  # o library-producer-demo-test

# 2. Compilar con Maven
mvn clean install

# 3. Verificar que se generó el JAR
ls -la target/*.jar
```

---

## 📝 Flujo del Proceso

1. **Generación del Adaptador** (`build_consumer_adapter` o `build_producer_adapter`)
   - Genera la estructura del proyecto
   - Compila con Maven (puede fallar si faltan dependencias)

2. **Copia de JARs** (`get_adapter` → `get_files_v2`)
   - Busca el JAR en: `{folders.output}/{library-name}/target/{library-name}-{version}.jar`
   - Copia el JAR a: `/tmp/installer/{library-name}-{version}.jar`
   - Copia el POM a: `/tmp/installer/{library-name}-{version}.pom`

3. **Creación del Instalador** (`build_installer`)
   - Busca JARs en `/tmp/installer/`
   - Crea el script `install.sh`
   - Crea el ZIP con los JARs, POMs y el script

---

## 🔍 Diagnóstico

### Verificar Logs

Los logs ahora muestran información detallada:

```
📦 Copiando JARs desde ./output a /tmp/installer...
✅ JAR copiado: ./output/library-consumer-demo-test/target/library-consumer-demo-test-1.0.0.jar -> /tmp/installer/library-consumer-demo-test-1.0.0.jar
✅ POM copiado: ./output/library-consumer-demo-test/pom.xml -> /tmp/installer/library-consumer-demo-test-1.0.0.pom
✅ JARs copiados exitosamente: ['library-consumer-demo-test-1.0.0.jar']
```

### Si Ves Errores

Si ves errores como:
```
❌ JAR no encontrado en ./output/library-consumer-demo-test/target/library-consumer-demo-test-1.0.0.jar
```

**Solución:**
1. Verifica que el proyecto existe: `ls -la output/library-consumer-demo-test/`
2. Verifica que se compiló: `ls -la output/library-consumer-demo-test/target/`
3. Si no existe, compila: `cd output/library-consumer-demo-test && mvn clean install`

---

## ✅ Verificación Rápida

Ejecuta estos comandos para verificar:

```bash
# 1. Verificar configuración
grep -A 2 "folders:" src/resources/config.yml

# 2. Verificar que existe el directorio de salida
ls -la output/

# 3. Verificar que la librería se generó
ls -la output/library-consumer-demo-test/  # o library-producer-demo-test

# 4. Verificar que se compiló
ls -la output/library-consumer-demo-test/target/*.jar

# 5. Si no existe, compilar
cd output/library-consumer-demo-test
mvn clean install
```

---

## 🚨 Errores Comunes

### Error 1: "JAR no encontrado en {ruta}"

**Causa:** El proyecto no se compiló o la ruta es incorrecta.

**Solución:**
```bash
cd output/library-consumer-demo-test
mvn clean install
```

### Error 2: "El directorio de la librería no existe"

**Causa:** El proyecto no se generó o la configuración `folders.output` es incorrecta.

**Solución:**
- Verifica que el endpoint `/generate-adapter` se ejecutó correctamente
- Verifica la configuración en `src/resources/config.yml`

### Error 3: "No se encontraron JARs en /tmp/installer después de copiar"

**Causa:** El proceso de copia falló silenciosamente.

**Solución:**
- Revisa los logs para ver el error específico
- Verifica permisos en `/tmp/installer`
- Verifica que el JAR existe en el directorio de origen

---

## 📌 Resumen

✅ **Mensajes de error mejorados** con información detallada
✅ **Validación antes de crear instalador** para detectar problemas temprano
✅ **Mejor manejo de excepciones** en cada paso

**Si el error persiste:**
1. Verifica que el proyecto se compiló correctamente
2. Revisa los logs para ver el error específico
3. Compila manualmente si es necesario
4. Verifica la configuración de `folders.output`

---

## 🔗 Ver También

- `SOLUCION_CONSUMER_GENERATE_ADAPTER.md` - Solución para consumer
- `SOLUCION_ENDPOINT_ASYNC_APIS.md` - Solución para async-apis
- `DONDE_SE_GUARDAN_LOS_ARCHIVOS.md` - Ubicación de archivos generados


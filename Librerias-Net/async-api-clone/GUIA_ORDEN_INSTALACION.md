# 📋 Guía de Orden de Instalación - Librería .NET

## 🎯 Instalación por Primera Vez

Esta guía explica el orden correcto de ejecución de los scripts para instalar la librería por primera vez.

---

## 📦 Paso 1: Extraer el ZIP del Instalador

```bash
# Extraer el ZIP del instalador
unzip installer-*.zip -d mi-proyecto/
cd mi-proyecto/
```

**Estructura después de extraer:**
```
mi-proyecto/
├── *.nupkg                    # Paquetes NuGet
├── install.sh                 # ⭐ Script principal de instalación
├── README.md                  # Documentación
├── appsettings.json           # Configuración
├── schemas/                   # Esquemas Avro
├── src/                       # Archivos fuente C# (opcional)
├── library/                   # Carpeta completa de librería
│   └── library-producer-*/
├── build/                     # Scripts de compilación (vacía por defecto)
│   └── README.md
└── run/                       # Scripts de ejecución (vacía por defecto)
    └── README.md
```

---

## 🔧 Paso 2: Ejecutar el Script Principal de Instalación

**Este es el script principal que hace TODO el trabajo de instalación:**

```bash
# Dar permisos de ejecución (si es necesario)
chmod +x install.sh

# Ejecutar el script de instalación
./install.sh
```

### ✅ ¿Qué hace `install.sh`?

El script `install.sh` realiza automáticamente los siguientes pasos:

1. **📦 Instalación de Paquetes NuGet**
   - Crea feed local en `~/.nuget/local-feed`
   - Copia paquetes `.nupkg` al feed local
   - Configura `NuGet.Config` si no existe

2. **📁 Configuración de Archivos**
   - Copia esquemas Avro a `schemas/` en la raíz del proyecto
   - Copia archivos fuente C# a `src/` (si existen)
   - Copia carpeta completa de librería a `library-producer-*/`
   - Copia `appsettings.json` a la raíz del proyecto

3. **🔧 Configuración del Proyecto**
   - Actualiza `.csproj` con exclusiones dinámicas
   - Agrega `GenerateAssemblyInfo=false` si es necesario
   - Limpia directorios `obj/` y `bin/`
   - Busca y actualiza referencias de proyecto (`CoreSecureProducer`, etc.)
   - Agrega `ProjectReference` al `.csproj` principal

4. **🔨 Compilación**
   - Compila la librería si es necesario
   - Recompila el proyecto principal

---

## 📝 Paso 3: Scripts Opcionales en `build/` (Pre-Compilación)

**Si tienes scripts personalizados en la carpeta `build/`, ejecútalos ANTES de compilar:**

```bash
# Ejecutar scripts de pre-compilación (si existen)
if [ -f build/pre-build.sh ]; then
    chmod +x build/pre-build.sh
    ./build/pre-build.sh
fi

# Ejecutar script de compilación personalizado (si existe)
if [ -f build/build.sh ]; then
    chmod +x build/build.sh
    ./build/build.sh
else
    # Compilación estándar con dotnet
    dotnet build
fi

# Ejecutar scripts de post-compilación (si existen)
if [ -f build/post-build.sh ]; then
    chmod +x build/post-build.sh
    ./build/post-build.sh
fi
```

**Ejemplos de scripts en `build/`:**
- `pre-build.sh` - Preparar entorno antes de compilar
- `build.sh` - Compilación personalizada
- `post-build.sh` - Tareas después de compilar (copiar DLLs, etc.)

---

## 🚀 Paso 4: Scripts Opcionales en `run/` (Ejecución)

**Si tienes scripts personalizados en la carpeta `run/`, ejecútalos para correr la aplicación:**

```bash
# Ejecutar script de inicio (si existe)
if [ -f run/start.sh ]; then
    chmod +x run/start.sh
    ./run/start.sh
elif [ -f run/run.sh ]; then
    chmod +x run/run.sh
    ./run/run.sh
else
    # Ejecución estándar con dotnet
    dotnet run
fi
```

**Ejemplos de scripts en `run/`:**
- `start.sh` - Iniciar el servicio/aplicación
- `run.sh` - Ejecutar en modo desarrollo
- `stop.sh` - Detener el servicio

---

## 📊 Resumen del Orden de Ejecución

### ✅ **Flujo Completo Recomendado:**

```bash
# 1. Extraer ZIP
unzip installer-*.zip -d mi-proyecto/
cd mi-proyecto/

# 2. Ejecutar script principal (HACE TODO)
chmod +x install.sh
./install.sh

# 3. (Opcional) Scripts de pre-compilación
if [ -f build/pre-build.sh ]; then
    ./build/pre-build.sh
fi

# 4. Compilar (si install.sh no lo hizo o quieres recompilar)
dotnet build

# 5. (Opcional) Scripts de post-compilación
if [ -f build/post-build.sh ]; then
    ./build/post-build.sh
fi

# 6. (Opcional) Ejecutar aplicación
if [ -f run/start.sh ]; then
    ./run/start.sh
else
    dotnet run
fi
```

### ⚡ **Flujo Mínimo (Recomendado para Primera Instalación):**

```bash
# 1. Extraer ZIP
unzip installer-*.zip -d mi-proyecto/
cd mi-proyecto/

# 2. Ejecutar script principal (TODO está incluido)
chmod +x install.sh
./install.sh

# ¡Listo! El script ya compiló todo.
# Si quieres ejecutar la aplicación:
dotnet run
```

---

## 🔍 Verificación Post-Instalación

Después de ejecutar `install.sh`, verifica que todo esté correcto:

```bash
# 1. Verificar que los paquetes están instalados
dotnet list package

# 2. Verificar que el feed local está configurado
dotnet nuget list source

# 3. Verificar que el proyecto compila
dotnet build

# 4. Verificar estructura de archivos
ls -la schemas/          # Esquemas Avro
ls -la src/              # Archivos fuente C# (si existen)
ls -la library-producer-*/  # Librería completa
```

---

## 📝 Notas Importantes

### ⚠️ **El script `install.sh` es AUTOSUFICIENTE**

- **NO necesitas** ejecutar scripts adicionales si `install.sh` se ejecutó correctamente
- El script ya:
  - ✅ Instala paquetes NuGet
  - ✅ Configura el proyecto
  - ✅ Compila la librería
  - ✅ Recompila el proyecto principal

### 📁 **Carpetas `build/` y `run/` son OPCIONALES**

- Estas carpetas están **vacías por defecto** (solo contienen README.md)
- Solo necesitas agregar scripts aquí si quieres personalizar el proceso
- Si no agregas scripts, puedes usar los comandos estándar de .NET:
  - `dotnet build` - Para compilar
  - `dotnet run` - Para ejecutar

### 🔄 **Reinstalación**

Si necesitas reinstalar:

```bash
# Limpiar instalación anterior (opcional)
rm -rf obj/ bin/ schemas/ src/ library-producer-*/

# Ejecutar install.sh de nuevo
./install.sh
```

---

## 🎯 Casos de Uso

### **Caso 1: Instalación Básica (Primera Vez)**
```bash
unzip installer-*.zip -d mi-proyecto/
cd mi-proyecto/
chmod +x install.sh
./install.sh
# ¡Listo! Ya puedes usar dotnet run
```

### **Caso 2: Instalación con Scripts Personalizados**
```bash
unzip installer-*.zip -d mi-proyecto/
cd mi-proyecto/

# Agregar tus scripts personalizados
# (editar build/pre-build.sh, run/start.sh, etc.)

chmod +x install.sh
./install.sh

# Ejecutar scripts personalizados
./build/pre-build.sh
dotnet build
./build/post-build.sh
./run/start.sh
```

### **Caso 3: Solo Instalación (Sin Compilación)**
```bash
unzip installer-*.zip -d mi-proyecto/
cd mi-proyecto/
chmod +x install.sh

# Modificar install.sh para saltar la compilación final
# O simplemente ejecutar y luego compilar manualmente
./install.sh
dotnet build  # Compilar cuando estés listo
```

---

## ❓ Preguntas Frecuentes

### **¿Necesito ejecutar scripts en `build/` y `run/`?**

**No**, estas carpetas están vacías por defecto. Solo agrega scripts si necesitas personalizar el proceso.

### **¿Qué pasa si `install.sh` falla?**

1. Revisa los logs del script
2. Verifica que tienes `.NET SDK` instalado: `dotnet --version`
3. Verifica permisos: `chmod +x install.sh`
4. Revisa el archivo `/tmp/dotnet-build.log` si hay errores de compilación

### **¿Puedo ejecutar `install.sh` múltiples veces?**

**Sí**, pero:
- Los paquetes NuGet se sobrescribirán
- Los archivos copiados se sobrescribirán
- El `.csproj` se actualizará (se crea backup automático)

### **¿Dónde se instalan los paquetes NuGet?**

En `~/.nuget/local-feed/` (feed local de NuGet)

---

## 📚 Referencias

- `README.md` - Documentación principal del instalador
- `build/README.md` - Información sobre scripts de compilación
- `run/README.md` - Información sobre scripts de ejecución

---

**Generado por:** async-api-clone


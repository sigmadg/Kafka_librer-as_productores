# 📦 Guía: Compilar e Instalar Librerías Maven

## 🔍 Situación Actual

Tienes los proyectos fuente pero necesitas compilarlos y generar los JARs para instalarlos en Maven local.

## 📋 Librerías Necesarias

1. **library-core-secure-producer-jdk-17-sb-3:1.0.0**
   - Proyecto fuente: `core-secure-producer-jdk-17-1.0.5`
   - Versión del proyecto: 1.0.5
   - Instalar como: 1.0.0 (sb-3)

2. **library-data-streaming-commons-jdk-17:1.0.1**
   - Proyecto fuente: `library-data-streaming-commons-jdk-21-1.0.3`
   - Versión del proyecto: 1.0.3
   - Instalar como: 1.0.1 (jdk-17)

## 🚀 Solución Automática

Ejecuta el script que compila e instala automáticamente:

```bash
./compilar_e_instalar_librerias.sh
```

Este script:
1. ✅ Compila los proyectos con Maven
2. ✅ Encuentra los JARs generados
3. ✅ Los instala en Maven local con los nombres y versiones correctos

## 🔧 Solución Manual

Si prefieres hacerlo manualmente:

### Paso 1: Compilar library-data-streaming-commons-jdk-17

```bash
cd ~/Documentos/librerias/Librerias-Java/library-data-streaming-commons-jdk-21-1.0.3
mvn clean install -DskipTests

# Instalar como jdk-17 versión 1.0.1
JAR_FILE=$(find target -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" | head -1)
mvn install:install-file \
  -Dfile="$JAR_FILE" \
  -DgroupId=com.gs.ftt \
  -DartifactId=library-data-streaming-commons-jdk-17 \
  -Dversion=1.0.1 \
  -Dpackaging=jar
```

### Paso 2: Compilar library-core-secure-producer-jdk-17-sb-3

```bash
cd ~/Documentos/librerias/Librerias-Java/core-secure-producer-jdk-17-1.0.5
mvn clean install -DskipTests

# Instalar como sb-3 versión 1.0.0
JAR_FILE=$(find target -name "*.jar" ! -name "*-sources.jar" ! -name "*-javadoc.jar" | head -1)
mvn install:install-file \
  -Dfile="$JAR_FILE" \
  -DgroupId=com.gs.ftt \
  -DartifactId=library-core-secure-producer-jdk-17-sb-3 \
  -Dversion=1.0.0 \
  -Dpackaging=jar
```

## ✅ Verificación

Después de compilar e instalar, verifica con:

```bash
./verificar_dependencias_maven.sh
```

Deberías ver:
- ✅ JAR encontrado: library-core-secure-producer-jdk-17-sb-3-1.0.0.jar
- ✅ JAR encontrado: library-data-streaming-commons-jdk-17-1.0.1.jar

## 📝 Notas Importantes

1. **Versiones diferentes**: Los proyectos tienen versiones diferentes a las que necesitas instalar
   - El script maneja esto automáticamente
   - Instala con los nombres y versiones que necesita el pom.xml generado

2. **Dependencias**: Asegúrate de que todas las dependencias estén disponibles antes de compilar

3. **JDK**: Asegúrate de tener JDK 17 configurado para compilar

## 🎯 Resultado

Después de ejecutar el script, las dependencias estarán disponibles en:
- `~/.m2/repository/com/gs/ftt/library-core-secure-producer-jdk-17-sb-3/1.0.0/`
- `~/.m2/repository/com/gs/ftt/library-data-streaming-commons-jdk-17/1.0.1/`

Y el endpoint `/generate-adapter` debería compilar correctamente con Maven.


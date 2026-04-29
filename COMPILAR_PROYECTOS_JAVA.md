# Guía para Compilar los Proyectos Java de Prueba

Esta guía explica cómo compilar los proyectos `proyecto-prueba-producer-java` y `proyecto-prueba-consumer-java`.

## Requisitos Previos

1. **Maven instalado** o **Maven Wrapper (mvnw)** disponible
2. **Java 17+** para el Producer
3. **Java 21+** para el Consumer
4. **Librerías instaladas** en el repositorio local de Maven (`~/.m2/repository`)

## Opción 1: Instalar Maven (Recomendado)

```bash
sudo apt-get update
sudo apt-get install maven
```

Verificar instalación:
```bash
mvn --version
```

## Opción 2: Usar Maven Wrapper

Los proyectos ya incluyen `mvnw` (Maven Wrapper). El wrapper descargará Maven automáticamente la primera vez que se ejecute.

## Pasos para Compilar

### Paso 1: Instalar las Librerías en el Repositorio Local

Las librerías deben estar instaladas en tu repositorio local de Maven antes de compilar los proyectos de prueba.

#### Opción A: Usar el Script Automático

```bash
cd /home/sigmadg/Documentos/librerias
./instalar-librerias-java.sh
```

#### Opción B: Instalar Manualmente

Instala las librerías en orden de dependencias:

```bash
# 1. library-data-streaming-commons
cd library-data-streaming-commons/library-data-streaming-commons-jdk-21-1.0.3
mvn clean install -DskipTests
# O si usas wrapper:
./mvnw clean install -DskipTests

# 2. library-cipher
cd ../../library-cipher/library-cipher-java-main
mvn clean install -DskipTests

# 3. core-secure-producer
cd ../../core-secure-producer/core-secure-producer-jdk-17-1.0.5
./mvnw clean install -DskipTests

# 4. core-secure-consumer
cd ../../core-secure-consumer/core-secure-consumer-jdk-21-1.0.4
mvn clean install -DskipTests
```

### Paso 2: Compilar los Proyectos de Prueba

Una vez que las librerías estén instaladas:

```bash
# Compilar Producer
cd /home/sigmadg/Documentos/librerias/proyecto-prueba-producer-java
./mvnw clean compile
# O si tienes Maven instalado:
mvn clean compile

# Compilar Consumer
cd /home/sigmadg/Documentos/librerias/proyecto-prueba-consumer-java
./mvnw clean compile
# O si tienes Maven instalado:
mvn clean compile
```

### Paso 3: Ejecutar los Proyectos

```bash
# Ejecutar Producer
cd proyecto-prueba-producer-java
./mvnw spring-boot:run

# Ejecutar Consumer (en otra terminal)
cd proyecto-prueba-consumer-java
./mvnw spring-boot:run
```

## Solución de Problemas

### Error: "Could not resolve dependencies"

**Causa:** Las librerías no están instaladas en el repositorio local.

**Solución:** Instala las librerías primero usando el Paso 1.

### Error: "Maven not found"

**Causa:** Maven no está instalado y el wrapper no está configurado correctamente.

**Solución:** 
1. Instala Maven: `sudo apt-get install maven`
2. O verifica que `mvnw` tenga permisos de ejecución: `chmod +x mvnw`

### Error: "maven-wrapper.properties not found"

**Causa:** Falta el directorio `.mvn/wrapper/` con los archivos del wrapper.

**Solución:** Los proyectos ya incluyen estos archivos. Si falta, créalos:
```bash
mkdir -p .mvn/wrapper
cat > .mvn/wrapper/maven-wrapper.properties << EOF
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip
wrapperUrl=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar
EOF
```

### Error: "Repository not accessible"

**Causa:** El repositorio Artifactory no está accesible.

**Solución:** Los `pom.xml` ya están configurados para usar el repositorio local primero. Asegúrate de instalar las librerías localmente.

## Verificar Instalación

Para verificar que las librerías están instaladas:

```bash
ls ~/.m2/repository/com/gs/ftt/
```

Deberías ver:
- `library-core-secure-producer-jdk-17/`
- `library-core-secure-consumer/`
- `library-data-streaming-commons/`
- `library-cipher-java/`

## Notas

- El Maven Wrapper descargará Maven automáticamente la primera vez (puede tardar unos minutos).
- Si las librerías ya están compiladas en sus directorios `target/`, puedes instalarlas directamente:
  ```bash
  mvn install:install-file -Dfile=target/nombre-libreria.jar -DgroupId=com.gs.ftt -DartifactId=nombre-artifact -Dversion=version -Dpackaging=jar
  ```


# Library Cipher Java

**Library Cipher Java** es una librería completa de cifrado que proporciona múltiples algoritmos de encriptación para proteger datos sensibles en aplicaciones Java. Soporta AES, RSA, ECIES, FPE (Format Preserving Encryption) y FERNET con integración fluida mediante anotaciones.

## 📋 Tabla de Contenidos

- [Características](#-características)
- [Algoritmos Soportados](#-algoritmos-soportados)
- [Instalación](#-instalación)
- [Uso Rápido](#-uso-rápido)
- [Configuración](#-configuración)
- [Ejemplos Detallados](#-ejemplos-detallados)
- [API Reference](#-api-reference)
- [Arquitectura](#-arquitectura)
- [Seguridad](#-seguridad)
- [Testing](#-testing)
- [Contribución](#-contribución)
- [Licencia](#-licencia)

## 🚀 Características

- **Múltiples Algoritmos**: AES, RSA, ECIES, FPE, FERNET
- **Cifrado por Anotaciones**: Utiliza `@Encrypted` para cifrar campos automáticamente
- **Thread-Safe**: Diseñado para aplicaciones concurrentes
- **Configuración Flexible**: Soporte para múltiples modos de operación
- **Integración Spring**: Compatible con aplicaciones Spring Boot
- **Alto Rendimiento**: Optimizado para entornos de producción
- **Manejo Seguro de Memoria**: Limpieza automática de datos sensibles

## 🔐 Algoritmos Soportados

| Algoritmo | Descripción | Uso Recomendado |
|-----------|-------------|-----------------|
| **AES-CBC** | Advanced Encryption Standard con CBC | Cifrado simétrico general |
| **AES-GCM** | AES con Galois/Counter Mode | Cifrado autenticado |
| **RSA-OAEP** | RSA con OAEP padding | Cifrado asimétrico seguro |
| **RSA-PKCS1** | RSA con PKCS#1 padding | Compatibilidad legacy |
| **ECIES** | Elliptic Curve Integrated Encryption | Cifrado de curva elíptica |
| **FERNET** | Symmetric encryption con autenticación | Tokens seguros |

## 📦 Instalación

### Maven

```xml
<dependency>
    <groupId>com.gs.ftt</groupId>
    <artifactId>library-cipher-java</artifactId>
    <version>1.1.2</version>
</dependency>
```

### Gradle

```gradle
implementation 'com.gs.ftt:library-cipher-java:1.1.2'
```

## ⚡ Uso Rápido

### Cifrado por Anotaciones

```java
import com.gs.ftt.cipher.annotations.Encrypted;
import com.gs.ftt.cipher.algorithms.enums.Algorithm;

public class UserData {
    @Encrypted(algorithm = Algorithm.AES_CBC_PKCS5PADDING)
    private String creditCardNumber;
    
    @Encrypted(algorithm = Algorithm.RSA_ECB_OAEPWITHSHA_256ANDMGF1PADDING)
    private String socialSecurityNumber;
    
    private String publicInfo; // No se cifra
    
    // getters y setters...
}
```




## 📚 Ejemplos Detallados

## 📖 API Reference

### Algoritmos Disponibles

```java
public enum Algorithm {
    RSA_ECB_OAEPWITHSHA_256ANDMGF1PADDING,  // RSA con OAEP padding
    AES_CBC_PKCS5PADDING,                    // AES en modo CBC
    ECIES_BC,                                // ECIES con BouncyCastle
    FERNET,                                  // FERNET encryption
    AES_GCM_NOPADDING,                       // AES en modo GCM
    RSA_ECB_PKCS1PADDING                     // RSA con PKCS#1 padding
}
```

### Interfaces Principales



### Clases de Cifrado

| Clase | Algoritmo | Constructor |
|-------|-----------|-------------|
| `AesCipherTool` | AES-CBC | `(secretKey, hash, mode)` |
| `AesGcmTool` | AES-GCM | `(secretKey, hash, mode)` |
| `RsaEcbCipherTool` | RSA-ECB | `(key, mode)` |
| `EciesCipherTool` | ECIES | `(key, mode)` |
| `FpeCipherTool` | FPE | `(key, tweak, alphabet, mode)` |
| `FernetCipherTool` | FERNET | `(key, mode, ttl)` |

## 🏗️ Arquitectura

La librería está diseñada con una arquitectura en capas que proporciona flexibilidad, mantenibilidad y extensibilidad:

```
com.gs.ftt.cipher/
├── algorithms/          # 🔐 Capa de Algoritmos Criptográficos
│   ├── aes/            # AES-CBC y AES-GCM
│   ├── rsa/            # RSA-ECB con diferentes paddings
│   ├── ecies/          # Elliptic Curve Integrated Encryption
│   ├── fpe/            # Format Preserving Encryption
│   ├── fernet/         # FERNET symmetric encryption
│   └── enums/          # Enumeraciones de algoritmos
├── annotations/         # 🏷️ Capa de Anotaciones
├── common/             # 🛠️ Capa de Abstracciones y Utilidades
├── constant/           # 📋 Capa de Constantes
├── exception/          # ⚠️ Capa de Manejo de Excepciones
├── factory/            # 🏭 Capa de Factories
└── model/              # 📊 Capa de Modelos
```

### 📋 Descripción Detallada de Capas

#### 🔐 **Capa de Algoritmos (`algorithms/`)**
**Propósito**: Implementaciones específicas de algoritmos criptográficos

**Contenido**:
- **`aes/`**: 
  - `AesCipherTool`: Herramienta principal para AES-CBC
  - `AesObjectCipher`: Implementación core del cifrado AES
  - `gcm/AesGcmTool`: Herramienta para AES-GCM
  - `gcm/AesGcmObjectCipher`: Implementación GCM con autenticación

- **`rsa/`**:
  - `RsaCipherTool`: Herramienta principal para RSA
  - `RsaCipher`: Implementación core RSA
  - `RsaCbaCipher`: RSA con CBA padding
  - `ecb/RsaEcbCipherTool`: RSA en modo ECB
  - `KeyUtil`: Utilidades para manejo de llaves RSA

- **`ecies/`**:
  - `EciesCipherTool`: Herramienta principal para ECIES
  - `EciesCipher`: Implementación de curvas elípticas
  - `KeyUtil`: Generación y manejo de llaves EC

- **`fpe/`**:
  - `FpeCipherTool`: Herramienta para Format Preserving Encryption
  - `FpeObjectCipher`: Mantiene formato original de datos

- **`fernet/`**:
  - `FernetCipherTool`: Herramienta para cifrado FERNET
  - `FernetObjectCipher`: Tokens seguros con TTL

- **`enums/`**:
  - `Algorithm`: Enumeración de todos los algoritmos soportados

#### 🏷️ **Capa de Anotaciones (`annotations/`)**
**Propósito**: Metadatos para el cifrado automático por anotaciones

**Contenido**:
- **`@Encrypted`**: Anotación principal que marca campos para cifrar
  - Especifica el algoritmo a usar
  - Se aplica a nivel de campo
  - Runtime retention para reflexión

#### 🛠️ **Capa de Abstracciones y Utilidades (`common/`)**
**Propósito**: Clases base, interfaces y utilidades compartidas

**Contenido**:
- **Interfaces Core**:
  - `ObjectCipher`: Interfaz base para todos los cifradores
  - Métodos: `apply(String)`, `apply(Field, Object)`, `cleanUp()`

- **Clases Abstractas**:
  - `AbstractCipherTool`: Base para herramientas de un solo algoritmo
  - `AbstractMultiCipherTool`: Base para herramientas multi-algoritmo
  - Maneja el flujo de cifrado y validación de tipos

- **Utilidades**:
  - `FieldAccessUtil`: Acceso por reflexión a campos privados
    - `getFieldValue()`: Obtiene valores de campos
    - `setField()`: Establece valores cifrados
    - Manejo seguro de getters/setters
  
  - `PropertiesUtil`: Carga configuración desde `cipher.properties`
  - `ManagerFactoryCipher`: Factory para crear instancias de cifradores

#### 📋 **Capa de Constantes (`constant/`)**
**Propósito**: Valores constantes utilizados en toda la librería

**Contenido**:
- **`CryptoConstants`**:
  - `RSA_PKCS1_ALGORITHM`: Algoritmo RSA
  - `ECIES`: Identificador para ECIES
  - `THREE_MINUTES`: TTL por defecto (180 segundos)
  - `ENCRYPTION_TYPE`: Tipo de cifrado por defecto

#### ⚠️ **Capa de Manejo de Excepciones (`exception/`)**
**Propósito**: Excepciones específicas del dominio criptográfico

**Contenido**:
- **`CryptoException`**: Excepción base para errores de cifrado
- **`FieldAccessError`**: Errores de acceso por reflexión
- Manejo centralizado de errores criptográficos

#### 🏭 **Capa de Factories (`factory/`)**
**Propósito**: Creación de instancias de cifradores

**Contenido**:
- **`ObjectCipherFactory`**: Interface para factories de cifradores
- **Factories específicas**:
  - `AesCipherFactory`: Crea instancias AES
  - `RsaEcbCipherFactory`: Crea instancias RSA-ECB
  - `EciesCipherFactory`: Crea instancias ECIES
  - `FernetCipherFactory`: Crea instancias FERNET
  - `AesCipherGcmFactory`: Crea instancias AES-GCM

#### 📊 **Capa de Modelos (`model/`)**
**Propósito**: Objetos de transferencia de datos

**Contenido**:
- **`Access`**: Modelo para configuración de acceso
  - Contiene llaves, configuraciones y parámetros
  - Usado por factories para crear cifradores

### 🔄 **Flujo de Arquitectura**

#### 1. **Inicialización**
```java
CipherTool tool = new CipherTool(access); // Factory pattern
```

#### 2. **Procesamiento por Reflexión**
```java
// AbstractMultiCipherTool.iterateObject()
for (Field field : object.getClass().getDeclaredFields()) {
    validateType(object, field); // Verifica @Encrypted
}
```

#### 3. **Creación de Cifrador Específico**
```java
// ManagerFactoryCipher.getCipher()
ObjectCipher cipher = factory.createCipher(mode, access);
```

#### 4. **Aplicación del Cifrado**
```java
// ObjectCipher.apply()
String encrypted = cipher.apply(originalValue);
FieldAccessUtil.setField(field, object, encrypted);
```

#### 5. **Limpieza de Recursos**
```java
cipher.cleanUp(); // Limpia ThreadLocals y recursos
```


## 🧪 Testing

### Ejecutar Tests

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar tests con cobertura
mvn clean test jacoco:report

# Ejecutar tests específicos
mvn test -Dtest=AesCipherToolTest
```

### Estructura de Tests

```
src/test/java/
├── algorithms/          # Tests por algoritmo
│   ├── aes/            # Tests AES
│   ├── rsa/            # Tests RSA
│   ├── ecies/          # Tests ECIES
│   ├── fpe/            # Tests FPE
│   └── fernet/         # Tests FERNET
└── common/             # Objetos de prueba
```

### Ejemplo de Test

```java
@Test
void testEncryptDecryptAES() {
    AesCipherTool encryptor = new AesCipherTool(secretKey, hash, Cipher.ENCRYPT_MODE);
    AesCipherTool decryptor = new AesCipherTool(secretKey, hash, Cipher.DECRYPT_MODE);
    
    TestObject obj = new TestObject("sensitive data");
    String original = obj.getData();
    
    encryptor.encrypt(obj);
    assertThat(obj.getData()).isNotEqualTo(original);
    
    decryptor.decrypt(obj);
    assertThat(obj.getData()).isEqualTo(original);
}
```



## 🔧 Troubleshooting

### Problemas Comunes

#### 1. InvalidKeyException
```java
// Problema: Llave inválida o malformada
// Solución: Verificar formato Base64 y longitud
String key = Base64.getEncoder().encodeToString(keyBytes);
```

#### 2. CryptoException durante descifrado
```java
// Problema: Datos corruptos o llave incorrecta
// Solución: Verificar integridad de datos
try {
    decryptor.decrypt(data);
} catch (CryptoException e) {
    log.error("Error de descifrado: {}", e.getMessage());
    // Manejar error apropiadamente
}
```


### Debugging

```java
// Habilitar logging detallado
logging.level.com.gs.ftt.cipher=DEBUG

// Verificar configuración
@Component
public class CipherHealthCheck {
    public boolean testCipherConfiguration() {
        try {
            TestObject test = new TestObject("test");
            encryptor.encrypt(test);
            decryptor.decrypt(test);
            return "test".equals(test.getData());
        } catch (Exception e) {
            return false;
        }
    }
}
```

## 🤝 Contribución

### Desarrollo Local

1. **Clonar repositorio**
```bash
git clone [repository-url]
cd library-cipher-java
```

2. **Configurar entorno**
```bash
# Java 21 requerido
java -version

# Compilar
mvn clean compile

# Ejecutar tests
mvn test
```

3. **Estructura del proyecto**
- Seguir convenciones de código existentes
- Añadir tests para nuevas funcionalidades
- Documentar APIs públicas
- Actualizar este README si es necesario

### Guías de Contribución

- **Issues**: Reportar bugs con pasos para reproducir
- **Pull Requests**: Incluir descripción detallada y tests
- **Código**: Seguir principios SOLID y clean code
- **Seguridad**: Reportar vulnerabilidades de forma privada

## 📄 Licencia

Este proyecto es propiedad de Goldman Sachs FTT. Todos los derechos reservados.

---



*Última actualización: Octubre 2025*
*Versión del documento: 1.0*

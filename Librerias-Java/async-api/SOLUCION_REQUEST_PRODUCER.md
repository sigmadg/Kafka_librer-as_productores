# 🔧 Solución: Request Producer Fallando

## 📋 Análisis del Request

Tu request está **bien formado** para producer. El análisis muestra:

✅ **Campos requeridos:** Todos presentes
✅ **asyncApiData:** Completo
✅ **Tópicos:** Bien definidos
✅ **Ambiente:** Coincide con el especificado

### Nombre del Tópico Generado

Para tu request, el nombre del tópico será:
```
TP-CREDITO-BALANCES-GLOBALES-V1-FUNCIONALIDAD-DEL-TOPICO-ADD
```

**Nota:** Para PRODUCER, los campos `unit`, `domain` y `version` en el tópico son **opcionales** y se ignoran. Se usan `unidad` y `dominio` del nivel superior.

---

## 🔍 Posibles Causas del Error

### 1. Error "No hay jars en /tmp/installer"

**Causa:** El proyecto no se compiló correctamente con Maven.

**Solución:**
```bash
# Verificar que el proyecto existe
ls -la output/library-producer-credito-balances-globales/

# Verificar que se compiló
ls -la output/library-producer-credito-balances-globales/target/*.jar

# Si no existe, compilar manualmente
cd output/library-producer-credito-balances-globales
mvn clean install
```

### 2. Error de Compilación Maven

**Causa:** Faltan dependencias o hay errores de compilación.

**Solución:**
- Revisa los logs de la aplicación para ver el error específico de Maven
- Verifica que todas las dependencias estén instaladas:
  ```bash
  ./verificar_dependencias_maven.sh
  ```

### 3. Error de Conexión al Schema Registry

**Causa:** El request no tiene `"offline": true` y está intentando conectar al Schema Registry.

**Solución:** Agrega `"offline": true` al request:
```json
{
  "asyncApiData": {...},
  "offline": true,
  ...
}
```

---

## ✅ Request Corregido

Aquí está tu request con las mejoras recomendadas:

```bash
curl 'http://coe:3002/ftt/specs-generator/v3/generate-adapter' \
  -H 'Content-Type: application/json' \
  -H 'x-idioma: es' \
  --data-raw '{
    "environment":"ENTORNO DE DESARROLLO",
    "host":"localhost:9092",
    "domain":"BALANCES-GLOBALES",
    "unit":"CREDITO",
    "asyncApiData":{
        "unidad":"CREDITO",
        "dominio":"BALANCES-GLOBALES",
        "version":"1.0.0",
        "descripcion":"Descripción",
        "numeroParticiones":1,
        "numeroReplicas":1,
        "idCliente":"ID-CLIENTE",
        "ambientes":[{
            "nombre":"ENTORNO DE DESARROLLO",
            "nombreCorto":"DEV",
            "descripcion":"ENTORNO DE DESARROLLO",
            "host":"localhost:9092",
            "particiones":1,
            "replicas":1,
            "numeroBrokers":1,
            "esquemaSeguridad":"plaintext",
            "certificatesFormat":null
        }],
        "topicos":[{
            "nombre":"FUNCIONALIDAD-DEL-TOPICO",
            "version":1,
            "accion":"add",
            "propiedades":[...],
            "particionTopico":false,
            "numeroReplicas":1,
            "numeroParticiones":1,
            "compression":"none",
            "payloadOperacion":"{...}"
        }],
        "tipoAsyncApi":"producer",
        "tipoEsquema":"AVRO"
    },
    "jdk":"21",
    "springVersion":"3",
    "libraryVersion":"1.0.1",
    "adapterVersion":"0.0.1",
    "offline":true
}'
```

**Cambios:**
- ✅ Agregado `"offline": true` para evitar conexión al Schema Registry
- ℹ️ Los campos `unit` y `domain` en el tópico son opcionales para producer (se pueden eliminar)

---

## 🔍 Diagnóstico

### Paso 1: Verificar Logs

Revisa los logs de la aplicación para ver el error específico. Los mensajes ahora son más descriptivos y te dirán exactamente qué falló.

### Paso 2: Verificar Compilación

Si el error es "No hay jars", verifica que el proyecto se compiló:

```bash
# Buscar el proyecto generado
find output -name "library-producer-credito-balances-globales" -type d

# Verificar compilación
ls -la output/library-producer-credito-balances-globales/target/*.jar
```

### Paso 3: Compilar Manualmente

Si no se compiló, compila manualmente:

```bash
cd output/library-producer-credito-balances-globales
mvn clean install
```

---

## 📝 Notas Importantes

### Para PRODUCER:
- ✅ Los campos `unit`, `domain` en el tópico son **opcionales**
- ✅ Se usan `unidad` y `dominio` del nivel superior
- ✅ El nombre del tópico se construye como: `TP-{unidad}-{dominio}-V{version}-{nombre}-{accion}`

### Para CONSUMER:
- ❌ Los campos `unit`, `domain`, `version` en el tópico son **requeridos**
- ❌ El nombre del tópico se construye como: `TP-{unit}-{domain}-V{version}-{nombre}-{accion}`

---

## 🚨 Errores Comunes

### Error 1: "No hay jars en /tmp/installer"

**Causa:** El proyecto no se compiló.

**Solución:**
1. Verifica los logs para ver el error de Maven
2. Compila manualmente: `cd output/library-producer-... && mvn clean install`
3. Verifica dependencias: `./verificar_dependencias_maven.sh`

### Error 2: Timeout al Schema Registry

**Causa:** No se especificó `offline: true`.

**Solución:** Agrega `"offline": true` al request.

### Error 3: Error de validación

**Causa:** Faltan campos requeridos.

**Solución:** Revisa el mensaje de error que ahora es más descriptivo.

---

## ✅ Verificación

Ejecuta el script de análisis:

```bash
python3 analizar_request_error.py
```

Este script analiza tu request y detecta problemas comunes.

---

## 📌 Resumen

✅ **Request bien formado** - Todos los campos requeridos están presentes
⚠️ **Recomendación:** Agrega `"offline": true` para evitar conexión al Schema Registry
🔍 **Si falla:** Revisa los logs para ver el error específico (ahora son más descriptivos)

**El problema más probable es que el proyecto no se compiló correctamente. Revisa los logs de la aplicación para ver el error específico de Maven.**


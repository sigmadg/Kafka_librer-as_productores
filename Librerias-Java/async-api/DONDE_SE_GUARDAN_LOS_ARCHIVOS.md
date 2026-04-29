# 📁 Dónde se Guardan los Archivos Generados

## 📋 Resumen

El servicio `async-api` guarda los archivos generados en **dos lugares principales**:

1. **S3 (Almacenamiento en la nube)** - Para archivos finales que se descargan
2. **Sistema de archivos local** - Para archivos temporales y de trabajo

---

## 🗂️ Ubicaciones por Tipo de Archivo

### 1. **AsyncAPI YAML** (`POST /async-apis`)

#### **Temporal (Local):**
- **Ubicación:** `/tmp/{filename}.yaml`
- **Ejemplo:** `/tmp/ev-snd-demo-test-v1.yaml`
- **Duración:** Se elimina después de subirlo a S3

#### **Final (S3):**
- **Bucket:** Configurado en `config-local.yml` → `bucket.name`
- **Path en S3:** `async_api/{filename}.yaml`
- **Acceso:** Link de descarga con URL presignada (válida por tiempo limitado)
- **Respuesta del endpoint:** `{"link_download": "http://..."}`

**Configuración:**
```yaml
# config-local.yml
bucket:
  name: test-sergio-1028945
  host: http://coe:7000
```

---

### 2. **Event Environment** (`POST /generate-adapter`)

#### **Ubicación Local:**
- **Path:** Configurado en `config-local.yml` → `folders.default_curl_output`
- **Valor por defecto (local):** `E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test`
- **Archivos generados:**
  - `{topic-name}.curl.txt` - Ejemplos de payloads para cada tópico
  - `topics.txt` - Lista de todos los tópicos

**Ejemplo:**
```
E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test/
  ├── TP-DEMO-TEST-V1-DEMO-ADD.curl.txt
  └── topics.txt
```

**Configuración:**
```yaml
# config-local.yml
folders:
  default_curl_output: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test
```

---

### 3. **Adaptadores Java (Producer/Consumer)** (`POST /generate-adapter`)

#### **Ubicación Local:**
- **Path:** Configurado en `config-local.yml` → `folders.output`
- **Valor por defecto (local):** `E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test`
- **Estructura generada:**
  ```
  {output_path}/
    └── library-producer-{unidad}-{dominio}/
        ├── src/
        │   └── main/
        │       ├── java/
        │       └── resources/
        └── pom.xml
  ```

**Ejemplo:**
```
E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test/
  └── library-producer-demo-test/
      ├── src/main/java/com/gs/ftt/...
      ├── src/main/resources/
      └── pom.xml
```

**Configuración:**
```yaml
# config-local.yml
folders:
  output: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test
```

---

### 4. **Instaladores ZIP** (`POST /generate-adapter`)

#### **Temporal (Local):**
- **Ubicación:** `/tmp/installer/`
- **Duración:** Se elimina después de crear el ZIP y subirlo a S3

#### **Local (Antes de S3):**
- **Path:** Configurado en `config-local.yml` → `folders.default_installer_output`
- **Valor por defecto (local):** `E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test`
- **Nombre:** `installer-{unidad}-{dominio}.zip`
- **Ejemplo:** `installer-demo-test.zip`

#### **Final (S3):**
- **Bucket:** Configurado en `config-local.yml` → `bucket.name`
- **Path en S3:** `adaptadores/installer-{unidad}-{dominio}.zip`
- **Acceso:** Link de descarga con URL presignada
- **Respuesta del endpoint:** `{"link_download": "http://..."}`

**Configuración:**
```yaml
# config-local.yml
folders:
  default_installer_output: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test
bucket:
  name: test-sergio-1028945
```

---

## 🔍 Configuración Actual (config-local.yml)

Según tu configuración actual:

```yaml
folders:
  default_curl_output: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test
  default_installer_output: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test
  default_example_output: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test
  output: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test
  schemas: E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores_backend_test

bucket:
  name: test-sergio-1028945
  host: http://coe:7000
```

**Nota:** Estas rutas son para Windows. En Linux, las rutas serían diferentes (ver `config-linux.yml` o `config-coe.yml`).

---

## 📊 Resumen de Ubicaciones

| Tipo de Archivo | Temporal (Local) | Final (Local) | Final (S3) |
|----------------|------------------|---------------|------------|
| **AsyncAPI YAML** | `/tmp/{filename}.yaml` | ❌ (se elimina) | ✅ `async_api/{filename}.yaml` |
| **Event Environment** | ❌ | ✅ `{default_curl_output}/` | ❌ |
| **Adaptadores Java** | ❌ | ✅ `{output}/library-{type}-{unit}-{domain}/` | ❌ |
| **Instaladores ZIP** | `/tmp/installer/` | ✅ `{default_installer_output}/installer-{unit}-{domain}.zip` | ✅ `adaptadores/installer-{unit}-{domain}.zip` |

---

## 🔄 Flujo de Almacenamiento

### Para `/async-apis`:
```
1. Genera YAML en memoria
2. Guarda temporalmente en /tmp/{filename}.yaml
3. Sube a S3 → async_api/{filename}.yaml
4. Elimina archivo temporal
5. Devuelve link de descarga de S3
```

### Para `/generate-adapter`:
```
1. Genera AsyncAPI YAML (igual que arriba)
2. Genera Event Environment → {default_curl_output}/
3. Genera Adaptador Java → {output}/library-{type}-{unit}-{domain}/
4. Crea Installer ZIP en /tmp/installer/
5. Copia ZIP a {default_installer_output}/
6. Sube ZIP a S3 → adaptadores/installer-{unit}-{domain}.zip
7. Elimina archivos temporales
8. Devuelve link de descarga de S3
```

---

## 💡 Notas Importantes

### Archivos Temporales
- Los archivos en `/tmp/` se eliminan automáticamente después de procesarlos
- No se conservan después de la generación

### Archivos Locales
- Los adaptadores Java y Event Environment se guardan **permanentemente** en el sistema de archivos local
- Puedes acceder a ellos directamente desde la ruta configurada
- Útiles para desarrollo y debugging

### Archivos en S3
- Solo los archivos **finales** (YAML e Installers) se suben a S3
- Se proporcionan links de descarga con expiración
- Los links son temporales (configurado en `S3Client.expiration`)

---

## 🔧 Cambiar las Ubicaciones

Para cambiar dónde se guardan los archivos, edita `src/resources/config-local.yml`:

```yaml
folders:
  default_curl_output: /ruta/deseada/event-environment
  default_installer_output: /ruta/deseada/installers
  output: /ruta/deseada/adaptadores
  schemas: /ruta/deseada/schemas
```

**Nota:** Después de cambiar la configuración, **reinicia el servidor** para que tome los nuevos valores.

---

## 📂 Estructura de Carpetas Típica

Después de generar varios adaptadores, tu carpeta de salida podría verse así:

```
{output_path}/
├── library-producer-demo-test/
│   ├── src/
│   └── pom.xml
├── library-consumer-demo-test/
│   ├── src/
│   └── pom.xml
├── TP-DEMO-TEST-V1-DEMO-ADD.curl.txt
├── topics.txt
└── installer-demo-test.zip
```

---

**¡Todos los archivos generados se guardan en estas ubicaciones!** 📁


# 🔧 Solución: Problema con Rutas de Windows en Linux

## 📋 Problema

El proyecto no se generó porque la configuración tenía rutas de Windows (`E:\Desarrollos\...`) pero estás ejecutando en Linux.

**Error detectado:**
- `config.yml` tenía: `output: E:\Desarrollos\DataStreaming\flujo_ci_cd\adaptadores`
- En Linux, esta ruta no existe
- El proyecto se intentó generar en una ruta inválida

---

## ✅ Solución Aplicada

Se actualizó `config.yml` para usar rutas relativas que funcionan en cualquier sistema:

```yaml
folders:
  default_curl_output: ./output
  default_installer_output: ./output
  default_example_output: ./output
  output: ./output
  schemas: ./output/schemas
```

**Ahora el proyecto se generará en:** `./output/library-producer-credito-balances-globales`

---

## 🔍 Verificación

### Paso 1: Verificar la Configuración

```bash
grep -A 5 "folders:" src/resources/config.yml
```

Deberías ver:
```yaml
folders:
  default_curl_output: ./output
  default_installer_output: ./output
  default_example_output: ./output
  output: ./output
  schemas: ./output/schemas
```

### Paso 2: Verificar que el Directorio Existe

```bash
ls -la output/
```

### Paso 3: Probar el Endpoint Nuevamente

Ahora que la configuración está corregida, prueba el endpoint `/generate-adapter` nuevamente. El proyecto debería generarse en:

```
output/library-producer-credito-balances-globales/
```

---

## 📝 Notas Importantes

### Archivos de Configuración Disponibles

Hay varios archivos de configuración:

1. **`config.yml`** - Configuración por defecto (ahora con rutas relativas)
2. **`config-local.yml`** - Para desarrollo local (rutas relativas)
3. **`config-linux.yml`** - Para Linux (rutas absolutas)
4. **`config-coe.yml`** - Para el entorno COE

### Selección de Configuración

La aplicación usa `config.yml` por defecto. Si necesitas usar otro archivo, puedes:

1. **Cambiar el archivo por defecto** en `src/config.py`:
   ```python
   @config_loader(file='config-local.yml')  # o config-linux.yml
   ```

2. **Usar variables de entorno** si la librería `library_config_vault` lo soporta

---

## ✅ Próximos Pasos

1. **Reinicia la aplicación** para que cargue la nueva configuración
2. **Prueba el endpoint** `/generate-adapter` nuevamente
3. **Verifica que el proyecto se genere** en `output/library-producer-credito-balances-globales/`

---

## 🚨 Si el Problema Persiste

Si después de actualizar la configuración el proyecto aún no se genera:

1. **Verifica permisos:**
   ```bash
   ls -ld output/
   chmod 755 output/  # Si es necesario
   ```

2. **Verifica que la aplicación cargó la nueva configuración:**
   - Revisa los logs al iniciar la aplicación
   - Debería mostrar la ruta de `folders.output`

3. **Verifica que el endpoint se ejecutó:**
   - Revisa los logs durante la ejecución del endpoint
   - Busca errores relacionados con la creación de directorios

---

## 📌 Resumen

✅ **Configuración actualizada** - Rutas de Windows cambiadas a rutas relativas
✅ **Compatible con Linux** - Las rutas relativas funcionan en cualquier sistema
✅ **Proyecto se generará en** - `./output/library-producer-credito-balances-globales/`

**Reinicia la aplicación y prueba el endpoint nuevamente.**


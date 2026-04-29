# 🔧 Solución: KeyError '17-3.0.0'

## 🔍 Problema

El error `KeyError: '17-3.0.0'` ocurre porque el código está intentando usar una clave que no existe en el diccionario `FACTORIES_PATH`.

**Causa:** El parámetro `springVersion` viene como `"3.0.0"` (string completo), pero el código necesita solo el número mayor (`3`) para generar la clave `"17-3"`.

---

## ✅ Solución Aplicada

Se corrigieron **dos lugares** en cada archivo (`producer_adapter.py` y `consumer_adapter.py`):

### 1. En el método `build_producer_adapter` / `build_consumer_adapter`
### 2. En el método `_generate_template` / `_generate_consumer_template`

**Código corregido:**
```python
spring_version_raw = kwargs.get("spring", 3)
# Extraer solo el número mayor de la versión de Spring Boot (ej: "3.0.0" -> 3, 3 -> 3)
if isinstance(spring_version_raw, str):
    spring_version = int(spring_version_raw.split('.')[0])
else:
    spring_version = int(spring_version_raw)
version_key = f"{jdk_version}-{spring_version}"
```

---

## 🔄 Reiniciar el Servidor

**IMPORTANTE:** Después de estos cambios, **debes reiniciar el servidor** para que los cambios surtan efecto:

```bash
# 1. Detener el servidor (Ctrl+C)
# 2. Reiniciar
cd /home/sigmadg/Documentos/librerias/Librerias-Java/async-api
./EJECUTAR.sh
```

---

## ✅ Versiones Soportadas

El código ahora soporta correctamente:

| springVersion en Request | version_key Generado | Clave en FACTORIES_PATH |
|--------------------------|---------------------|------------------------|
| `"2.7.0"` | `"17-2"` o `"21-2"` | ✅ Existe |
| `"3.0.0"` | `"17-3"` o `"21-3"` | ✅ Existe |
| `"3.1.0"` | `"17-3"` o `"21-3"` | ✅ Existe |
| `"2"` | `"17-2"` o `"21-2"` | ✅ Existe |
| `"3"` | `"17-3"` o `"21-3"` | ✅ Existe |

---

## 📝 Claves Válidas en FACTORIES_PATH

Las únicas claves válidas son:
- `"17-2"` - JDK 17 + Spring Boot 2.x
- `"17-3"` - JDK 17 + Spring Boot 3.x
- `"21-2"` - JDK 21 + Spring Boot 2.x
- `"21-3"` - JDK 21 + Spring Boot 3.x

---

## 🧪 Probar de Nuevo

Después de reiniciar el servidor, prueba el endpoint `/generate-adapter` con:

```json
{
  "asyncApiData": {...},
  "jdk": "17",
  "springVersion": "3.0.0",
  ...
}
```

**Debería funcionar correctamente ahora.** ✅

---

## ⚠️ Si el Error Persiste

1. **Verifica que el servidor se haya reiniciado** - Los cambios en Python requieren reinicio
2. **Verifica los logs del servidor** - Deberían mostrar si hay algún otro error
3. **Verifica que los archivos se hayan guardado correctamente** - Revisa que los cambios estén en los archivos

---

**¡Con estos cambios y un reinicio del servidor, el error debería estar resuelto!** 🚀


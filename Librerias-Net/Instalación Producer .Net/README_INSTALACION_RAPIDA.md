# ⚡ Guía Rápida de Instalación - Producer y Consumer .NET

Instrucciones concisas para instalar y ejecutar un Producer y Consumer genérico.

---

## 📋 Prerrequisitos

- Python 3.10+ con entorno virtual
- .NET SDK 6.0+
- Kafka ejecutándose
- Postman (opcional, para pruebas)

---

## 🚀 Instalación Rápida

### 1. Generar la Librería

```bash
cd async-api-clone
source venv/bin/activate
# Compilar para generar la librería
python app.py
```

### 2. Instalar en el Producer

```bash
# Colocar el ZIP en el directorio raíz del producer
cd ms-neto-simple-producer-dotnet-prueba
unzip installer-*.zip

# Dar permisos y ejecutar instalación
chmod +x installer-*/install.sh
./installer-*/install.sh
```

### 3. Compilar el Proyecto

```bash
cd installer-*/library/library-producer-*/Build
chmod +x build
./build
```

**Si hay errores:** El script indicará el archivo y línea con el problema. Corrige y vuelve a ejecutar.

### 4. Ejecutar el Producer

```bash
cd installer-*/library/library-producer-*
chmod +x run start
./start
./run
```

### 5. Ejecutar el Consumer

```bash
cd Consumer
dotnet run
```

---

## 📮 Probar con Postman

**POST** `http://localhost:5000/compras-add`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "transaccion": {
    "id": "41548017-7cde-4ab6-b352-7359c1c61248",
    "fechaHora": "2024/09/1112:36:12",
    "nombre": "SERGIO-PRUEBA-V1-COMPRAS",
    "accion": "ADD",
    "fechaInicioProceso": "2024-01-15T11:16:29.584-UTC-6",
    "fechaFinProceso": "2024-01-15T11:16:30.016-UTC-6"
  },
  "operacion": {
    "idCompra": "202508271949558000",
    "idConciliacion": "202508271949558000",
    "idTipoOperacion": 9,
    "idTienda": 2384,
    "idIndicadorOperacion": 1,
    "numeroEmpleadoAutorizador": "1080954",
    "numeroEmpleadoCajero": "10090925",
    "fueraDeLinea": true,
    "fechaOperacion": "10/10/2025",
    "fechaRegistroCentral": "14/10/2025",
    "montoTotalCompra": "500.26",
    "ipTerminal": "192.168.1.100|CAJA(3)",
    "pagos": [
      {
        "idTipo": 1,
        "monto": "550.22",
        "referencia": "a12255225fd85621115155gs11",
        "numeroVales": 0,
        "importeRecibido": "600"
      }
    ],
    "articulos": [
      {
        "id": "77752246355335",
        "idTipoDescuento": 1,
        "codigoBarras": "7501055321234",
        "cantidad": 2,
        "costo": "15",
        "ieps": "0",
        "importeDescuento": "2",
        "iva": "16",
        "precio": "18"
      }
    ]
  }
}
```

---

## ⚠️ Solución Rápida de Errores

| Error | Solución |
|-------|----------|
| `Permission denied` | `chmod +x <archivo>` |
| `carácter extraño` en build | Revisa el archivo y línea indicados, corrige y vuelve a ejecutar |
| `.csproj file not found` | Verifica que el ZIP contenga el `.csproj` |
| `Kafka connection failed` | Verifica que Kafka esté ejecutándose y la configuración en `appsettings.json` |
| `Consumer no recibe mensajes` | Verifica `GroupId` único y `AutoOffsetReset: Earliest` |

---

## ✅ Checklist

- [ ] Librería generada
- [ ] `install.sh` ejecutado
- [ ] `build` ejecutado sin errores
- [ ] `start` y `run` ejecutados
- [ ] Consumer ejecutándose
- [ ] Petición de Postman exitosa

---

**📚 Para más detalles, consulta `README_INSTALACION_COMPLETA.md`**


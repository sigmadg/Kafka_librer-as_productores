# Demo LaTeX - Library Data Streaming Commons

## Descripción

Esta presentación LaTeX compara las implementaciones Java y .NET de `library-data-streaming-commons`, demostrando la equivalencia funcional entre ambas versiones.

## Contenido de la Presentación

1. **Introducción**: Qué es Library Data Streaming Commons y objetivos del proyecto
2. **Comparación de Estructura**: Directorios, paquetes/namespaces, organización
3. **Comparación de Clases Principales**: 
   - ConnectionProperties
   - ConsumerProperties
   - ErrorUtil
   - PropertiesUtil
   - Serializadores (JSON, Avro)
   - Modelos de datos
   - Y más...
4. **Comparación de Funcionalidad**: Tabla comparativa de características
5. **Pruebas de Funcionalidad**: Tests, resultados, validación
6. **Conclusiones**: Resumen y recomendaciones

## Requisitos

Para compilar la presentación necesitas:

- `pdflatex` (LaTeX)
- Paquetes LaTeX:
  - beamer
  - babel (spanish)
  - graphicx
  - listings
  - booktabs
  - Y otros estándar de beamer

## Compilación

```bash
cd library-data-streaming-commons/demo
pdflatex demo-library-data-streaming-commons.tex
pdflatex demo-library-data-streaming-commons.tex  # Segunda pasada para referencias
```

## Archivos Necesarios

La presentación no requiere archivos externos adicionales.

## Estructura de la Presentación

- **Portada**: Título, autor, fecha
- **6 Secciones principales** con múltiples slides cada una
- **Comparaciones lado a lado** de código Java vs .NET
- **Tablas comparativas** de funcionalidades
- **Ejemplos de código** con syntax highlighting
- **Resultados de tests** y validaciones
- **Información sobre serialización JSON y Avro**

## Personalización

Puedes modificar:
- Autor: Línea `\author{Equipo de Desarrollo}`
- Fecha: Línea `\date{Noviembre 2025}`
- Instituto: Línea `\institute[GS FTT]{...}`
- Colores y tema: Modificar `\usetheme{...}`

## Notas

- La presentación está en español
- Usa el tema `CambridgeUS` de beamer (puedes cambiarlo)
- Incluye código con syntax highlighting usando el paquete `listings`
- Las comparaciones están en formato de tablas para claridad
- Incluye información específica sobre serialización JSON y Avro


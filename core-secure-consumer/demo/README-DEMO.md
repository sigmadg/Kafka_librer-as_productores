# Demo LaTeX - Core Secure Consumer

## Descripción

Esta presentación LaTeX compara las implementaciones Java y .NET de `core-secure-consumer`, demostrando la equivalencia funcional entre ambas versiones.

## Contenido de la Presentación

1. **Introducción**: Qué es Core Secure Consumer y objetivos del proyecto
2. **Comparación de Estructura**: Directorios, paquetes/namespaces, organización
3. **Comparación de Clases Principales**: 
   - CipherManager
   - ConsumerWorker
   - KafkaListenersAutoconfigure
   - ConfigReader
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
cd core-secure-consumer
pdflatex demo-core-secure-consumer.tex
pdflatex demo-core-secure-consumer.tex  # Segunda pasada para referencias
```

## Archivos Necesarios

La presentación requiere:
- `../ejemplo/udl.png` (logo de la universidad, opcional)
- `beamer_udl_theme.sty` (si quieres usar el tema personalizado)

Si no tienes estos archivos, puedes:
1. Comentar la línea `\titlegraphic{\includegraphics[height=1.5cm]{../ejemplo/udl}}`
2. O crear una imagen placeholder

## Estructura de la Presentación

- **Portada**: Título, autor, fecha
- **6 Secciones principales** con múltiples slides cada una
- **Comparaciones lado a lado** de código Java vs .NET
- **Tablas comparativas** de funcionalidades
- **Ejemplos de código** con syntax highlighting
- **Resultados de tests** y validaciones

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


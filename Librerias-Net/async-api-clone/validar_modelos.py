#!/usr/bin/env python3
"""
Script de validación para verificar si async-api-clone está generando los modelos correctamente.
"""

import os
import sys
import json
from pathlib import Path

def validar_esquemas_avro(output_dir="output"):
    """Valida si los esquemas Avro se están generando"""
    print("=" * 60)
    print("📋 VALIDACIÓN DE ESQUEMAS AVRO")
    print("=" * 60)
    
    # Convertir a ruta absoluta si es relativa
    if not os.path.isabs(output_dir):
        output_dir = os.path.abspath(output_dir)
    
    schemas_dir = Path(output_dir) / "schemas"
    schemas_dir_abs = schemas_dir.resolve()
    
    if not schemas_dir.exists():
        print(f"❌ El directorio de esquemas no existe: {schemas_dir_abs}")
        print(f"   📍 Ruta completa: {schemas_dir_abs}")
        print(f"   💡 Esto significa que los esquemas no se están generando.")
        print(f"   💡 La ruta se resuelve desde: {os.getcwd()}")
        return False
    
    avsc_files = list(schemas_dir.glob("*.avsc"))
    
    if not avsc_files:
        print(f"⚠️  El directorio existe pero no contiene archivos .avsc: {schemas_dir}")
        return False
    
    print(f"✅ Directorio de esquemas encontrado: {schemas_dir_abs}")
    print(f"✅ Archivos .avsc encontrados: {len(avsc_files)}")
    print("\n📄 Archivos .avsc:")
    for avsc_file in avsc_files:
        print(f"   - {avsc_file.name}")
        # Intentar leer y validar el esquema
        try:
            with open(avsc_file, 'r') as f:
                schema = json.load(f)
                schema_name = schema.get('name', 'N/A')
                schema_namespace = schema.get('namespace', 'N/A')
                fields_count = len(schema.get('fields', []))
                print(f"     └─ Nombre: {schema_name}")
                print(f"     └─ Namespace: {schema_namespace}")
                print(f"     └─ Campos: {fields_count}")
        except Exception as e:
            print(f"     └─ ⚠️  Error al leer esquema: {e}")
    
    return True

def validar_modelos_csharp(output_dir="output", unit="demo", domain="test"):
    """Valida si los modelos C# se están generando"""
    print("\n" + "=" * 60)
    print("📋 VALIDACIÓN DE MODELOS C#")
    print("=" * 60)
    
    # Buscar librerías generadas
    library_dirs = list(Path(output_dir).glob("library-*-*"))
    
    if not library_dirs:
        print(f"❌ No se encontraron librerías generadas en: {output_dir}")
        return False
    
    print(f"✅ Librerías encontradas: {len(library_dirs)}")
    
    for library_dir in library_dirs:
        print(f"\n📦 Librería: {library_dir.name}")
        
        # Buscar directorio Models
        models_dirs = list(library_dir.rglob("Models"))
        
        if not models_dirs:
            print(f"   ❌ No se encontró directorio Models en {library_dir}")
            continue
        
        for models_dir in models_dirs:
            print(f"   📁 Directorio Models: {models_dir}")
            
            cs_files = list(models_dir.glob("*.cs"))
            
            if not cs_files:
                print(f"   ⚠️  El directorio Models está vacío (no hay archivos .cs)")
                print(f"      💡 Los modelos no se están generando correctamente.")
            else:
                print(f"   ✅ Archivos .cs encontrados: {len(cs_files)}")
                print(f"   📄 Modelos generados:")
                for cs_file in cs_files:
                    print(f"      - {cs_file.name}")
                    # Leer primeras líneas para ver el namespace
                    try:
                        with open(cs_file, 'r') as f:
                            lines = f.readlines()[:10]
                            for line in lines:
                                if 'namespace' in line:
                                    print(f"        └─ {line.strip()}")
                                    break
                    except Exception as e:
                        print(f"        └─ ⚠️  Error al leer: {e}")

def validar_estructura_proyecto(output_dir="output", unit="demo", domain="test"):
    """Valida la estructura del proyecto generado"""
    print("\n" + "=" * 60)
    print("📋 VALIDACIÓN DE ESTRUCTURA DEL PROYECTO")
    print("=" * 60)
    
    library_dirs = list(Path(output_dir).glob("library-*-*"))
    
    for library_dir in library_dirs:
        print(f"\n📦 Librería: {library_dir.name}")
        
        # Verificar estructura .NET
        csproj_files = list(library_dir.glob("*.csproj"))
        if csproj_files:
            print(f"   ✅ Proyecto .NET encontrado: {csproj_files[0].name}")
        else:
            print(f"   ⚠️  No se encontró archivo .csproj")
        
        # Verificar estructura de directorios
        expected_paths = [
            "src/com/gs/ftt",
            "src/com/gs/ftt/producer" if "producer" in library_dir.name else "src/com/gs/ftt/consumer",
        ]
        
        for expected_path in expected_paths:
            full_path = library_dir / expected_path
            if full_path.exists():
                print(f"   ✅ {expected_path}/ existe")
            else:
                print(f"   ❌ {expected_path}/ no existe")

def main():
    """Función principal"""
    print("\n" + "=" * 60)
    print("🔍 VALIDADOR DE GENERACIÓN DE MODELOS - async-api-clone")
    print("=" * 60)
    print()
    
    # Obtener directorio de salida desde argumentos o usar default
    output_dir = sys.argv[1] if len(sys.argv) > 1 else "output"
    
    if not os.path.exists(output_dir):
        print(f"❌ El directorio de salida no existe: {output_dir}")
        print(f"   💡 Ejecuta este script desde el directorio raíz de async-api-clone")
        sys.exit(1)
    
    # Ejecutar validaciones
    esquemas_ok = validar_esquemas_avro(output_dir)
    validar_modelos_csharp(output_dir)
    validar_estructura_proyecto(output_dir)
    
    # Resumen
    print("\n" + "=" * 60)
    print("📊 RESUMEN")
    print("=" * 60)
    
    if esquemas_ok:
        print("✅ Los esquemas Avro se están generando correctamente")
    else:
        print("❌ Los esquemas Avro NO se están generando")
        print("   💡 Verifica que el proceso de generación de adaptadores esté funcionando")
    
    models_dirs = list(Path(output_dir).rglob("Models"))
    cs_files = []
    for models_dir in models_dirs:
        cs_files.extend(list(models_dir.glob("*.cs")))
    
    if cs_files:
        print(f"✅ Se encontraron {len(cs_files)} modelo(s) C# generado(s)")
    else:
        print("❌ NO se encontraron modelos C# generados")
        print("   💡 Los modelos deberían estar en: output/library-*/src/com/gs/ftt/*/Models/")
        print("   💡 Verifica los logs de async-api-clone durante la generación")
    
    print("\n" + "=" * 60)

if __name__ == "__main__":
    main()


#!/usr/bin/env python3
"""
Script para generar clases stub manualmente cuando los esquemas no se generan.
Esto es un workaround temporal hasta que async-api-clone se reinicie con los cambios.
"""

import os
import sys
from pathlib import Path

def generar_clase_stub(class_name, namespace, output_path):
    """Genera una clase C# stub básica"""
    class_content = f'''using System;

namespace {namespace}.Models
{{
    /// <summary>
    /// Stub class for {class_name} (schema not available)
    /// </summary>
    public class {class_name}
    {{
        // TODO: Add properties based on your Avro schema
        // This is a stub class generated when the schema was not found
    }}
}}
'''
    
    os.makedirs(output_path, exist_ok=True)
    class_file = os.path.join(output_path, f"{class_name}.cs")
    
    with open(class_file, 'w') as f:
        f.write(class_content)
    
    print(f"✅ Clase stub generada: {class_file}")
    return class_file

def main():
    """Función principal"""
    print("=" * 60)
    print("🔧 GENERADOR DE CLASES STUB - Workaround Temporal")
    print("=" * 60)
    print()
    
    # Configuración
    base_dir = Path(__file__).parent
    library_path = base_dir / "output" / "library-producer-demo-test"
    models_path = library_path / "src" / "com" / "gs" / "ftt" / "producer" / "demo" / "test" / "Models"
    
    package = "com.gs.ftt.producer.demo.test"
    
    # Nombre de la clase basado en el tópico: TP-DEMO-TEST-V1-DEMO-ADD -> DemoTestAdd
    class_name = "DemoTestAdd"  # O puedes cambiarlo según necesites
    
    print(f"📁 Ruta de modelos: {models_path}")
    print(f"📦 Package: {package}")
    print(f"🏷️  Nombre de clase: {class_name}")
    print()
    
    if not library_path.exists():
        print(f"❌ La librería no existe: {library_path}")
        print(f"   💡 Primero debes generar el adaptador ejecutando la petición POST")
        sys.exit(1)
    
    # Generar clase stub
    try:
        generar_clase_stub(class_name, package, models_path)
        print()
        print("✅ Clase stub generada exitosamente")
        print()
        print("📋 Próximos pasos:")
        print("   1. Reinicia async-api-clone para que cargue los cambios")
        print("   2. Regenera el adaptador ejecutando la petición POST")
        print("   3. O completa manualmente la clase stub con las propiedades correctas")
    except Exception as e:
        print(f"❌ Error al generar clase stub: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)

if __name__ == "__main__":
    main()


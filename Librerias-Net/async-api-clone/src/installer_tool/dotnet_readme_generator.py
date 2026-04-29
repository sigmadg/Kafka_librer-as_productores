"""Generador de README para instaladores .NET"""
import re


def generate_dotnet_readme(nupkgs):
    """Genera un README con instrucciones de instalación para paquetes NuGet"""
    readme = '''# 📦 Instalador de Librería .NET

Este instalador contiene los paquetes NuGet generados por `async-api-clone`.

## 📋 Contenido

'''
    
    for nupkg in nupkgs:
        pkg_name = nupkg.replace('.nupkg', '')
        version_pattern = r'\.(\d+\.\d+\.\d+(?:\.\d+)?(?:-[a-zA-Z0-9\-\.]+)?)$'
        match = re.search(version_pattern, pkg_name)
        
        if match:
            pkg_version = match.group(1)
            pkg_name_only = pkg_name[:match.start()].rstrip('.')
        else:
            parts = pkg_name.rsplit('.', 1)
            if len(parts) == 2 and parts[1].isdigit():
                pkg_name_only = parts[0]
                pkg_version = parts[1]
            else:
                pkg_name_only = pkg_name
                pkg_version = "1.0.0"
        
        readme += f'- **{nupkg}**\n'
        readme += f'  - Nombre del paquete: `{pkg_name_only}`\n'
        readme += f'  - Versión: `{pkg_version}`\n\n'
    
    readme += '''## 🚀 Instalación Rápida

### Método 1: Script Automático (Recomendado)

```bash
# Dar permisos de ejecución
chmod +x install.sh

# Ejecutar el script
./install.sh
```

El script:
1. ✅ Crea un feed local de NuGet en `~/.nuget/local-feed`
2. ✅ Copia los paquetes al feed local
3. ✅ Configura NuGet para usar el feed local

### Método 2: Instalación Manual

```bash
# 1. Crear feed local
mkdir -p ~/.nuget/local-feed

# 2. Copiar paquetes
cp *.nupkg ~/.nuget/local-feed/

# 3. Configurar NuGet
dotnet nuget add source ~/.nuget/local-feed --name local-feed
```

## 📝 Usar en tu Proyecto

Después de instalar, agrega el paquete a tu proyecto .NET:

```bash
cd /ruta/a/tu/proyecto
dotnet add package NOMBRE_DEL_PAQUETE --version VERSION --source local-feed
```

**Ejemplo:**
```bash
dotnet add package Gs.Ftt.Library.Producer.demo.test --version 1.0.0 --source local-feed
```

O edita tu `.csproj` manualmente:

```xml
<ItemGroup>
  <PackageReference Include="NOMBRE_DEL_PAQUETE" Version="VERSION" />
</ItemGroup>
```

## ✅ Verificar Instalación

```bash
# Listar paquetes instalados
dotnet list package

# Verificar que el feed está configurado
dotnet nuget list source
```

## 🐛 Solución de Problemas

### Error: "No se encontró el paquete"

1. Verifica que el paquete está en el feed local:
   ```bash
   ls -la ~/.nuget/local-feed/
   ```

2. Verifica que el feed está configurado:
   ```bash
   dotnet nuget list source
   ```

3. Si no está, agrégalo:
   ```bash
   dotnet nuget add source ~/.nuget/local-feed --name local-feed
   ```

### Error: "Permission denied" al ejecutar install.sh

```bash
chmod +x install.sh
./install.sh
```

## 📚 Más Información

Para más detalles, consulta: `GUIA_INSTALACION_DOTNET.md`

## 💡 Notas Importantes

- Los modelos C# están **compilados en el .nupkg** (no se incluyen como archivos .cs)
- El feed local es para desarrollo. Para producción, usa un servidor NuGet privado
- Los esquemas Avro (si existen) se copian a `schemas/` en la raíz de tu proyecto

---
**Generado por:** async-api-clone
'''
    
    return readme

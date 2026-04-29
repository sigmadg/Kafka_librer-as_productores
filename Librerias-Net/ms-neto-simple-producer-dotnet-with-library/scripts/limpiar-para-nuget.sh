#!/bin/bash

# Script para limpiar el proyecto y prepararlo para usar paquetes NuGet

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_DIR"

echo "=========================================="
echo "🧹 Limpiando proyecto para usar NuGet"
echo "=========================================="
echo ""

# 1. Limpiar build artifacts
echo "1️⃣  Limpiando artifacts de compilación..."
dotnet clean ms-neto-simple-producer-dotnet.csproj 2>/dev/null || true
echo "   ✅ Limpieza completada"
echo ""

# 2. Limpiar caché de NuGet
echo "2️⃣  Limpiando caché de NuGet..."
dotnet nuget locals all --clear
echo "   ✅ Caché limpiada"
echo ""

# 3. Remover ProjectReference si existe
echo "3️⃣  Verificando ProjectReference..."
if grep -q "ProjectReference.*LibraryProducerdemotest" ms-neto-simple-producer-dotnet.csproj; then
    echo "   ⚠️  ProjectReference encontrada, será removida..."
    # Crear backup
    cp ms-neto-simple-producer-dotnet.csproj ms-neto-simple-producer-dotnet.csproj.backup
    echo "   📋 Backup creado: ms-neto-simple-producer-dotnet.csproj.backup"
    
    # Remover ProjectReference usando sed
    sed -i '/<!-- Referencia a la librería generada por async-api-clone -->/,+2d' ms-neto-simple-producer-dotnet.csproj
    echo "   ✅ ProjectReference removida"
else
    echo "   ✅ No hay ProjectReference"
fi
echo ""

# 4. Remover PackageReference si existe (para reinstalar)
echo "4️⃣  Verificando PackageReference existente..."
if grep -q "Gs.Ftt.Library.Producer.demo.test" ms-neto-simple-producer-dotnet.csproj; then
    echo "   ⚠️  PackageReference encontrada, será removida..."
    dotnet remove package Gs.Ftt.Library.Producer.demo.test 2>/dev/null || true
    echo "   ✅ PackageReference removida"
else
    echo "   ✅ No hay PackageReference"
fi
echo ""

# 5. Verificar feed local
echo "5️⃣  Verificando feed local de NuGet..."
if dotnet nuget list source | grep -q "local-feed"; then
    FEED_PATH=$(dotnet nuget list source | grep "local-feed" -A 1 | tail -1 | awk '{print $NF}')
    echo "   ✅ Feed local configurado: $FEED_PATH"
    
    # Verificar que el paquete existe
    if [ -f "$FEED_PATH/Gs.Ftt.Library.Producer.demo.test.0.0.1.nupkg" ]; then
        echo "   ✅ Paquete 0.0.1 encontrado en feed local"
    else
        echo "   ⚠️  Paquete 0.0.1 NO encontrado en feed local"
        echo "   📋 Paquetes disponibles:"
        ls -1 "$FEED_PATH"/*.nupkg 2>/dev/null | xargs -n1 basename || echo "      (ninguno)"
    fi
else
    echo "   ❌ Feed local NO está configurado"
    echo "   💡 Configurando feed local..."
    mkdir -p ~/.nuget/local-feed
    dotnet nuget add source ~/.nuget/local-feed --name local-feed 2>/dev/null || true
    echo "   ✅ Feed local configurado"
fi
echo ""

# 6. Limpiar directorios de build
echo "6️⃣  Limpiando directorios bin y obj..."
rm -rf bin/ obj/ 2>/dev/null || true
echo "   ✅ Directorios limpiados"
echo ""

echo "=========================================="
echo "✅ Proyecto limpiado y listo para NuGet"
echo "=========================================="
echo ""
echo "📋 Próximos pasos:"
echo ""
echo "1. Instalar el paquete:"
echo "   dotnet add package Gs.Ftt.Library.Producer.demo.test --version 0.0.1 --source local-feed"
echo ""
echo "2. Si el error persiste, intenta:"
echo "   dotnet restore --no-cache"
echo ""
echo "3. Verificar instalación:"
echo "   dotnet list package"
echo ""
echo "4. Compilar:"
echo "   dotnet build"
echo ""


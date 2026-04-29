# 1. Eliminar feeds incorrectos
echo "🔍 Eliminando feeds incorrectos..."
dotnet nuget remove source local-feed 2>/dev/null || true
dotnet nuget remove source "local-feed" 2>/dev/null || true

# 2. Verificar feeds restantes
echo ""
echo "📋 Feeds configurados:"
dotnet nuget list source

# 3. Configurar feed local correcto
echo ""
echo "🔧 Configurando feed local correcto..."
mkdir -p ~/.nuget/local-feed
dotnet nuget add source ~/.nuget/local-feed --name local-feed

# 4. Verificar que el paquete existe
echo ""
echo "📦 Verificando que el paquete está en el feed..."
ls -la ~/.nuget/local-feed/Gs.Ftt.Library.Producer.sergio.prueba*.nupkg

# 5. Limpiar caché
echo ""
echo "🧹 Limpiando caché de NuGet..."
dotnet nuget locals all --clear

# 6. Agregar manualmente al .csproj (si no está)
echo ""
echo "📝 Verificando .csproj..."
if ! grep -q "Gs.Ftt.Library.Producer.sergio.prueba" ms-neto-simple-producer-dotnet.csproj; then
    echo "   ⚠️  Paquete no encontrado en .csproj, agrégalo manualmente"
    echo "   Edita ms-neto-simple-producer-dotnet.csproj y agrega:"
    echo "   <PackageReference Include=\"Gs.Ftt.Library.Producer.sergio.prueba\" Version=\"0.0.1\" />"
else
    echo "   ✅ Paquete ya está en .csproj"
fi

# 7. Restaurar y compilar
echo ""
echo "🔄 Restaurando paquetes..."
dotnet restore ms-neto-simple-producer-dotnet.csproj

echo ""
echo "🔨 Compilando..."
dotnet build ms-neto-simple-producer-dotnet.csproj --configuration Release

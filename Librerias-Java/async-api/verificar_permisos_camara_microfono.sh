#!/bin/bash
# Script para verificar y configurar permisos de cámara y micrófono

echo "=========================================="
echo "  Verificación de Cámara y Micrófono"
echo "=========================================="
echo ""

echo "📹 Verificando dispositivos de cámara..."
CAMERAS=$(ls -la /dev/video* 2>/dev/null | wc -l)
if [ $CAMERAS -gt 0 ]; then
    echo "   ✅ Se encontraron $CAMERAS dispositivo(s) de cámara"
    ls -la /dev/video* 2>/dev/null | awk '{print "      " $10}'
else
    echo "   ⚠️  No se encontraron dispositivos de cámara"
fi
echo ""

echo "🎤 Verificando dispositivos de audio..."
AUDIO_INPUTS=$(pactl list sources short 2>/dev/null | grep -i input | wc -l)
if [ $AUDIO_INPUTS -gt 0 ]; then
    echo "   ✅ Se encontraron dispositivos de entrada de audio:"
    pactl list sources short 2>/dev/null | grep -i input | awk '{print "      " $2}'
else
    echo "   ⚠️  No se encontraron dispositivos de entrada de audio"
fi
echo ""

echo "🔍 Verificando permisos de usuario..."
GROUPS=$(groups)
if echo "$GROUPS" | grep -q "video"; then
    echo "   ✅ Usuario está en el grupo 'video' (necesario para cámara)"
else
    echo "   ⚠️  Usuario NO está en el grupo 'video'"
    echo "      Para agregar: sudo usermod -a -G video $USER"
fi

if echo "$GROUPS" | grep -q "audio"; then
    echo "   ✅ Usuario está en el grupo 'audio' (necesario para micrófono)"
else
    echo "   ⚠️  Usuario NO está en el grupo 'audio'"
    echo "      Para agregar: sudo usermod -a -G audio $USER"
fi
echo ""

echo "🌐 Verificando Chrome..."
if command -v google-chrome &> /dev/null || command -v chromium-browser &> /dev/null; then
    echo "   ✅ Chrome/Chromium está instalado"
    
    # Verificar si Chrome puede acceder a los dispositivos
    echo ""
    echo "💡 Para habilitar cámara/micrófono en Chrome:"
    echo "   1. Abre Chrome"
    echo "   2. Ve a: chrome://settings/content/camera"
    echo "   3. O ve a: chrome://settings/content/microphone"
    echo "   4. Asegúrate de que esté en 'Preguntar antes de acceder'"
    echo ""
    echo "   O desde el sitio web:"
    echo "   - Haz clic en el ícono de candado (🔒) en la barra de direcciones"
    echo "   - Cambia 'Cámara' y 'Micrófono' a 'Permitir'"
else
    echo "   ⚠️  Chrome no está instalado o no está en el PATH"
fi
echo ""

echo "=========================================="
echo "📝 Solución rápida si no funciona:"
echo "=========================================="
echo ""
echo "1. Verifica que los dispositivos estén conectados"
echo "2. Asegúrate de que Chrome tenga permisos en el sitio"
echo "3. Verifica permisos del sistema:"
echo "   - Cámara: ls -la /dev/video*"
echo "   - Audio: pactl list sources"
echo "4. Reinicia Chrome después de cambiar permisos"
echo "=========================================="




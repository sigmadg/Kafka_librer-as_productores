#!/bin/bash
# Solución completa para VirtualBox + KVM (incluye manejo de Docker)

echo "=========================================="
echo "  Solución Completa VirtualBox + KVM"
echo "=========================================="
echo ""

# Verificar Docker
DOCKER_RUNNING=false
if systemctl is-active --quiet docker 2>/dev/null || pgrep -x dockerd > /dev/null; then
    DOCKER_RUNNING=true
    echo "⚠️  Docker está corriendo (puede estar usando KVM)"
    echo ""
fi

# Verificar estado de KVM
echo "🔍 Verificando estado de KVM..."
if lsmod | grep -q "^kvm"; then
    echo "   ⚠️  KVM está ACTIVO"
    lsmod | grep "^kvm"
    KVM_ACTIVE=true
else
    echo "   ✅ KVM está DESHABILITADO"
    KVM_ACTIVE=false
fi
echo ""

# Si KVM está activo, proceder con la solución
if [ "$KVM_ACTIVE" = true ]; then
    echo "🔧 SOLUCIÓN PASO A PASO:"
    echo "=========================================="
    echo ""
    
    if [ "$DOCKER_RUNNING" = true ]; then
        echo "Opción 1: Detener Docker temporalmente (recomendado)"
        echo "   Esto liberará KVM para VirtualBox"
        echo ""
        read -p "¿Deseas detener Docker ahora? (s/n): " stop_docker
        
        if [ "$stop_docker" = "s" ] || [ "$stop_docker" = "S" ]; then
            echo ""
            echo "🛑 Deteniendo Docker..."
            sudo systemctl stop docker 2>&1
            if [ $? -eq 0 ]; then
                echo "   ✅ Docker detenido"
                sleep 2
            else
                echo "   ⚠️  No se pudo detener Docker automáticamente"
                echo "   Intenta manualmente: sudo systemctl stop docker"
            fi
            echo ""
        fi
    fi
    
    echo "🔧 Deshabilitando módulos KVM..."
    echo "   (Se te pedirá tu contraseña de sudo)"
    echo ""
    
    sudo modprobe -r kvm_amd kvm 2>&1
    
    if [ $? -eq 0 ]; then
        echo ""
        echo "✅ KVM deshabilitado exitosamente"
        echo ""
        
        # Verificar
        if lsmod | grep -q "^kvm"; then
            echo "   ⚠️  KVM todavía está activo"
            echo "   Puede que necesites reiniciar el sistema"
        else
            echo "   ✅ Confirmado: KVM está deshabilitado"
        fi
        echo ""
        
        echo "=========================================="
        echo "✅ LISTO: Ahora puedes ejecutar VirtualBox"
        echo "=========================================="
        echo ""
        
        if [ "$DOCKER_RUNNING" = true ] && [ "$stop_docker" = "s" ]; then
            echo "📝 IMPORTANTE:"
            echo "   • Docker está detenido"
            echo "   • Para volver a iniciar Docker después de usar VirtualBox:"
            echo "     sudo systemctl start docker"
            echo ""
        fi
        
        echo "📝 Para volver a habilitar KVM después:"
        echo "   sudo modprobe kvm_amd kvm"
        echo ""
        
    else
        echo ""
        echo "❌ Error al deshabilitar KVM"
        echo ""
        echo "💡 SOLUCIONES ALTERNATIVAS:"
        echo ""
        echo "1. Si Docker está corriendo, deténlo primero:"
        echo "   sudo systemctl stop docker"
        echo "   sudo modprobe -r kvm_amd kvm"
        echo ""
        echo "2. Reinicia el sistema (esto deshabilitará KVM temporalmente)"
        echo ""
        echo "3. Usa VirtualBox sin aceleración de hardware:"
        echo "   En VirtualBox: Configuración > Sistema > Aceleración"
        echo "   Desmarca 'Habilitar VT-x/AMD-V'"
        echo ""
    fi
else
    echo "✅ KVM ya está deshabilitado"
    echo "   VirtualBox debería funcionar sin problemas"
    echo ""
fi

echo "=========================================="


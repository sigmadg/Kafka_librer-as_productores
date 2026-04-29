#!/bin/bash
# Script completo para solucionar el problema de VirtualBox con KVM

echo "=========================================="
echo "  Solucionador VirtualBox + KVM"
echo "=========================================="
echo ""

# Verificar estado actual
echo "🔍 Verificando estado de KVM..."
if lsmod | grep -q "^kvm"; then
    echo "   ⚠️  KVM está ACTIVO (bloqueando VirtualBox)"
    lsmod | grep "^kvm"
    KVM_ACTIVE=true
else
    echo "   ✅ KVM está DESHABILITADO"
    KVM_ACTIVE=false
fi
echo ""

# Verificar procesos usando KVM
echo "🔍 Verificando procesos que puedan estar usando KVM..."
PROCESOS=$(ps aux | grep -E "(qemu|kvm|libvirt|docker)" | grep -v grep | grep -v "$0")
if [ -n "$PROCESOS" ]; then
    echo "   ⚠️  Procesos encontrados que pueden estar usando KVM:"
    echo "$PROCESOS" | head -5
    echo ""
    echo "   💡 Considera cerrar estos procesos antes de continuar"
    echo ""
    read -p "¿Deseas continuar de todos modos? (s/n): " continuar
    if [ "$continuar" != "s" ] && [ "$continuar" != "S" ]; then
        echo "Operación cancelada."
        exit 0
    fi
else
    echo "   ✅ No se encontraron procesos activos usando KVM"
fi
echo ""

# Si KVM está activo, deshabilitarlo
if [ "$KVM_ACTIVE" = true ]; then
    echo "🔧 Deshabilitando módulos KVM..."
    echo "   (Se te pedirá tu contraseña de sudo)"
    echo ""
    
    sudo modprobe -r kvm_amd kvm 2>&1
    
    if [ $? -eq 0 ]; then
        echo ""
        echo "✅ KVM deshabilitado exitosamente"
        echo ""
        
        # Verificar que se deshabilitó
        echo "🔍 Verificando estado final..."
        if lsmod | grep -q "^kvm"; then
            echo "   ⚠️  KVM todavía está activo. Puede haber procesos bloqueándolo."
        else
            echo "   ✅ Confirmado: KVM está deshabilitado"
        fi
        echo ""
        
        echo "=========================================="
        echo "✅ LISTO: Ahora puedes ejecutar VirtualBox"
        echo "=========================================="
        echo ""
        echo "📝 Notas importantes:"
        echo "   • VirtualBox ahora debería funcionar correctamente"
        echo "   • Si usas Docker u otras herramientas que requieren KVM,"
        echo "     ejecuta: ./enable_kvm.sh para volver a habilitarlo"
        echo "   • O ejecuta: sudo modprobe kvm_amd kvm"
        echo ""
    else
        echo ""
        echo "❌ Error al deshabilitar KVM"
        echo ""
        echo "Posibles causas:"
        echo "   1. Hay procesos activos usando KVM (Docker, QEMU, etc.)"
        echo "   2. Necesitas permisos de administrador"
        echo ""
        echo "Soluciones:"
        echo "   1. Cierra Docker: sudo systemctl stop docker"
        echo "   2. Cierra otras VMs o contenedores"
        echo "   3. Intenta de nuevo ejecutando: sudo modprobe -r kvm_amd kvm"
        echo ""
    fi
else
    echo "✅ KVM ya está deshabilitado"
    echo "   VirtualBox debería funcionar sin problemas"
    echo ""
fi

echo "=========================================="


#!/bin/bash
# Script completo para solucionar el problema de VirtualBox con KVM

echo "=========================================="
echo "  Solucionador de VirtualBox + KVM"
echo "=========================================="
echo ""

# Función para verificar estado de KVM
check_kvm_status() {
    echo "📊 Verificando estado actual de KVM..."
    if lsmod | grep -q "^kvm"; then
        echo "   ⚠️  KVM está ACTIVO (esto bloquea VirtualBox)"
        lsmod | grep "^kvm"
        return 1
    else
        echo "   ✅ KVM está DESHABILITADO (VirtualBox puede funcionar)"
        return 0
    fi
}

# Función para deshabilitar KVM
disable_kvm() {
    echo ""
    echo "🔧 Deshabilitando módulos KVM..."
    sudo modprobe -r kvm_amd kvm 2>&1
    
    if [ $? -eq 0 ]; then
        echo "   ✅ KVM deshabilitado exitosamente"
        return 0
    else
        echo "   ❌ Error al deshabilitar KVM"
        echo "   Verificando si hay procesos usando KVM..."
        ps aux | grep -E "(qemu|kvm|libvirt)" | grep -v grep
        return 1
    fi
}

# Función para habilitar KVM
enable_kvm() {
    echo ""
    echo "🔧 Habilitando módulos KVM..."
    sudo modprobe kvm_amd kvm 2>&1
    
    if [ $? -eq 0 ]; then
        echo "   ✅ KVM habilitado exitosamente"
        return 0
    else
        echo "   ❌ Error al habilitar KVM"
        return 1
    fi
}

# Verificar estado inicial
check_kvm_status
INITIAL_STATUS=$?

# Si KVM está activo, deshabilitarlo
if [ $INITIAL_STATUS -eq 1 ]; then
    echo ""
    echo "⚠️  KVM está bloqueando VirtualBox"
    echo "   Deshabilitando KVM para permitir que VirtualBox funcione..."
    echo ""
    
    disable_kvm
    
    if [ $? -eq 0 ]; then
        echo ""
        echo "=========================================="
        echo "✅ LISTO: Ahora puedes ejecutar VirtualBox"
        echo "=========================================="
        echo ""
        echo "📝 Notas importantes:"
        echo "   • VirtualBox ahora debería funcionar correctamente"
        echo "   • Si usas Docker u otras herramientas que requieren KVM,"
        echo "     ejecuta: ./enable_kvm.sh para volver a habilitarlo"
        echo ""
        
        # Verificar estado final
        echo "🔍 Verificación final:"
        check_kvm_status
        
    else
        echo ""
        echo "❌ No se pudo deshabilitar KVM automáticamente"
        echo "   Puede que haya procesos activos usando KVM"
        echo "   Intenta cerrar Docker, QEMU u otras VMs antes de ejecutar este script"
    fi
else
    echo ""
    echo "✅ KVM ya está deshabilitado"
    echo "   VirtualBox debería funcionar sin problemas"
fi

echo ""
echo "=========================================="


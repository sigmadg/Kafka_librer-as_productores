#!/bin/bash
# Script para verificar el estado de KVM sin necesidad de sudo

echo "=========================================="
echo "  Verificación de Estado KVM"
echo "=========================================="
echo ""

echo "📊 Estado actual de los módulos KVM:"
if lsmod | grep -q "^kvm"; then
    echo "   ⚠️  KVM está ACTIVO"
    echo ""
    lsmod | grep "^kvm"
    echo ""
    echo "   Esto bloquea VirtualBox. Necesitas deshabilitarlo."
    echo ""
    echo "   Ejecuta este comando:"
    echo "   sudo modprobe -r kvm_amd kvm"
    echo ""
    exit 1
else
    echo "   ✅ KVM está DESHABILITADO"
    echo ""
    echo "   VirtualBox debería funcionar correctamente ahora."
    echo ""
    exit 0
fi


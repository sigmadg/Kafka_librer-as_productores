#!/bin/bash
# Script para deshabilitar KVM y permitir que VirtualBox use AMD-V

echo "Deshabilitando módulos KVM para VirtualBox..."
sudo modprobe -r kvm_amd kvm 2>/dev/null

if [ $? -eq 0 ]; then
    echo "✓ KVM deshabilitado exitosamente"
    echo "Ahora puedes ejecutar VirtualBox normalmente"
    echo ""
    echo "Para volver a habilitar KVM después, ejecuta:"
    echo "  sudo modprobe kvm_amd kvm"
else
    echo "✗ Error al deshabilitar KVM. Puede que ya esté deshabilitado o haya un proceso usando KVM."
    echo "Verifica con: lsmod | grep kvm"
fi


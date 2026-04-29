#!/bin/bash
# Script para volver a habilitar KVM después de usar VirtualBox

echo "Habilitando módulos KVM..."
sudo modprobe kvm_amd kvm

if [ $? -eq 0 ]; then
    echo "✓ KVM habilitado exitosamente"
else
    echo "✗ Error al habilitar KVM"
fi


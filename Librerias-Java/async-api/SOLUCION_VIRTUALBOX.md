# Solución para VirtualBox: Error AMD-V/KVM

## 🔍 Estado Actual
- ✅ Verificación completada
- ⚠️  KVM está ACTIVO y bloqueando VirtualBox

## 🚀 Pasos para Solucionar

### Paso 1: Deshabilitar KVM
Ejecuta este comando en tu terminal (te pedirá tu contraseña):

```bash
sudo modprobe -r kvm_amd kvm
```

### Paso 2: Verificar que funcionó
Ejecuta el script de verificación:

```bash
./verificar_kvm.sh
```

Si muestra "✅ KVM está DESHABILITADO", entonces VirtualBox debería funcionar.

### Paso 3: Ejecutar VirtualBox
Ahora puedes ejecutar VirtualBox normalmente desde tu aplicación.

## 📝 Scripts Disponibles

1. **`./verificar_kvm.sh`** - Verifica el estado de KVM (no requiere sudo)
2. **`./fix_virtualbox_kvm.sh`** - Intenta deshabilitar KVM automáticamente (requiere sudo)
3. **`./enable_kvm.sh`** - Vuelve a habilitar KVM cuando termines con VirtualBox

## ⚠️  Notas Importantes

- Después de cerrar VirtualBox, si necesitas usar Docker u otras herramientas que requieren KVM, ejecuta:
  ```bash
  sudo modprobe kvm_amd kvm
  ```

- Si el problema persiste después de deshabilitar KVM, puede ser necesario reiniciar el sistema.

## 🔄 Comandos Rápidos

```bash
# Deshabilitar KVM
sudo modprobe -r kvm_amd kvm

# Verificar estado
./verificar_kvm.sh

# Habilitar KVM (cuando termines con VirtualBox)
sudo modprobe kvm_amd kvm
```


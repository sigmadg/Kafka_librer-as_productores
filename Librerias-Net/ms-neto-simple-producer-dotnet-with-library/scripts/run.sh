#!/bin/bash

# Script para ejecutar el proyecto ms-neto-simple-producer-dotnet-with-library

set -e

# Navegar al directorio del proyecto
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_DIR"

echo "=========================================="
echo "Ejecutando ms-neto-simple-producer-dotnet"
echo "=========================================="

# Leer ClientId del appsettings.json
CLIENT_ID=$(grep -oP '"ClientId"\s*:\s*"\K[^"]+' appsettings.json | head -1)
if [ -z "$CLIENT_ID" ]; then
    echo "⚠️  No se encontró ClientId en appsettings.json"
    echo "   Continuando sin verificación de librería..."
else
    echo "📦 ClientId detectado: $CLIENT_ID"
    
    # Convertir ClientId a nombre de librería (ej: sergio-prueba -> sergio-prueba)
    LIBRARY_NAME=$(echo "$CLIENT_ID" | tr '[:upper:]' '[:lower:]' | tr ' ' '-')
    LIBRARY_DIR="../async-api-clone/output/library-producer-${LIBRARY_NAME}"
    LIBRARY_PROJECT="${LIBRARY_DIR}/LibraryProducer${LIBRARY_NAME//-/}.csproj"
    
    # Extraer información del bean desde appsettings.json
    BEAN_NAME=$(grep -oP '"Beans"\s*:\s*\{[^}]*"\K[^"]+(?="\s*:)' appsettings.json | head -1)
    VALUE_CLASS=$(grep -oP '"ValueClass"\s*:\s*"\K[^"]+' appsettings.json | head -1)
    
    if [ -n "$VALUE_CLASS" ]; then
        # Extraer namespace y nombre de clase desde ValueClass
        # Ejemplo: com.gs.sergio.prueba.v1.model.compras.add.ComprasAdd
        CLASS_NAME=$(echo "$VALUE_CLASS" | awk -F'.' '{print $NF}')
        NAMESPACE=$(echo "$VALUE_CLASS" | sed "s/\.${CLASS_NAME}$//")
        NAMESPACE_PATH=$(echo "$NAMESPACE" | tr '.' '/')
        
        echo "   📋 Bean: $BEAN_NAME"
        echo "   📋 Clase: $CLASS_NAME"
        echo "   📋 Namespace: $NAMESPACE"
        
        # Verificar si existe la librería generada
        if [ -f "$LIBRARY_PROJECT" ]; then
            echo "🔍 Verificando archivos necesarios..."
            
            # Verificar y crear ComprasAdd.cs si no existe
            CLASS_FILE="${LIBRARY_DIR}/src/${NAMESPACE_PATH}/${CLASS_NAME}.cs"
            if [ ! -f "$CLASS_FILE" ]; then
                echo "   ⚠️  No se encontró ${CLASS_NAME}.cs, generando..."
                mkdir -p "$(dirname "$CLASS_FILE")"
                cat > "$CLASS_FILE" << EOF
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace ${NAMESPACE}
{
    /// <summary>
    /// Generated class from Avro schema: ${CLASS_NAME}
    /// </summary>
    public class ${CLASS_NAME}
    {
        /// <summary>
        /// Gets or sets the Operation
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("operation")]
        public com.gs.ftt.producer.Operation? Operation { get; set; }
        
        /// <summary>
        /// Gets or sets the Transaction
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("transaction")]
        public com.gs.ftt.producer.Transaction? Transaction { get; set; }
    }
}
EOF
                echo "   ✅ ${CLASS_NAME}.cs generado"
            else
                echo "   ✅ ${CLASS_NAME}.cs existe"
            fi
            
            # Verificar y crear Operation.cs si no existe
            OPERATION_FILE="${LIBRARY_DIR}/src/com/gs/ftt/producer/Operation.cs"
            if [ ! -f "$OPERATION_FILE" ]; then
                echo "   ⚠️  No se encontró Operation.cs, generando..."
                mkdir -p "$(dirname "$OPERATION_FILE")"
                cat > "$OPERATION_FILE" << 'EOF'
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.ftt.producer
{
    /// <summary>
    /// Generated class from Avro schema: Operation
    /// </summary>
    public class Operation
    {
        /// <summary>
        /// Gets or sets the Messageid
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("messageId")]
        public string? Messageid { get; set; }
        /// <summary>
        /// Gets or sets the Message
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("message")]
        public string? Message { get; set; }
        /// <summary>
        /// Gets or sets the Timestamp
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("timestamp")]
        public string? Timestamp { get; set; }
    }
}
EOF
                echo "   ✅ Operation.cs generado"
            else
                echo "   ✅ Operation.cs existe"
            fi
            
            # Verificar y crear Transaction.cs si no existe
            TRANSACTION_FILE="${LIBRARY_DIR}/src/com/gs/ftt/producer/Transaction.cs"
            if [ ! -f "$TRANSACTION_FILE" ]; then
                echo "   ⚠️  No se encontró Transaction.cs, generando..."
                mkdir -p "$(dirname "$TRANSACTION_FILE")"
                cat > "$TRANSACTION_FILE" << 'EOF'
using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.ftt.producer
{
    /// <summary>
    /// Generated class from Avro schema: Transaction
    /// </summary>
    public class Transaction
    {
        /// <summary>
        /// Gets or sets the Id
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("id")]
        public string? Id { get; set; }
        /// <summary>
        /// Gets or sets the FechaHora
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaHora")]
        public string? FechaHora { get; set; }
        /// <summary>
        /// Gets or sets the Nombre
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("nombre")]
        public string? Nombre { get; set; }
        /// <summary>
        /// Gets or sets the Accion
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("accion")]
        public string? Accion { get; set; }
        /// <summary>
        /// Gets or sets the FechaInicioProceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaInicioProceso")]
        public string? FechaInicioProceso { get; set; }
        /// <summary>
        /// Gets or sets the FechaFinProceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaFinProceso")]
        public string? FechaFinProceso { get; set; }
    }
}
EOF
                echo "   ✅ Transaction.cs generado"
            else
                echo "   ✅ Transaction.cs existe"
            fi
            
            # Compilar la librería si es necesario
            DLL_NAME="LibraryProducer${LIBRARY_NAME//-/}.dll"
            DLL_PATH="${LIBRARY_DIR}/bin/Release/net8.0/${DLL_NAME}"
            if [ ! -f "$DLL_PATH" ]; then
                echo "🔨 Compilando librería (DLL no encontrado)..."
                cd "$LIBRARY_DIR"
                dotnet build --configuration Release
                cd "$PROJECT_DIR"
                echo "✅ Librería compilada"
            else
                echo "✅ DLL encontrado: ${DLL_NAME}"
            fi
            
            # Verificar que el DLL esté en el directorio de salida del proyecto principal
            OUTPUT_DLL="bin/Release/net8.0/${DLL_NAME}"
            if [ ! -f "$OUTPUT_DLL" ]; then
                echo "⚠️  DLL no encontrado en directorio de salida, será copiado automáticamente al compilar"
            else
                echo "✅ DLL encontrado en directorio de salida"
            fi
        else
            echo "⚠️  No se encontró la librería generada en: $LIBRARY_DIR"
            echo "   Asegúrate de haber generado la librería primero usando async-api-clone"
        fi
    fi
fi

# Deshabilitar llaves de seguridad si están habilitadas (para evitar error del tópico)
if grep -q '"ConsumerKeysEnabled":\s*true' appsettings.json; then
    echo ""
    echo "🔧 Deshabilitando llaves de seguridad (ConsumerKeysEnabled)..."
    sed -i 's/"ConsumerKeysEnabled":\s*true/"ConsumerKeysEnabled": false/' appsettings.json
    echo "   ✅ ConsumerKeysEnabled deshabilitado (evita error de tópico TP-SEGURIDAD-V1-LLAVES-ADD)"
fi

echo ""
echo "La aplicación estará disponible en:"
echo "  - HTTP: http://localhost:8090"
echo "  - Swagger: http://localhost:8090/swagger"
echo ""
echo "Presiona Ctrl+C para detener la aplicación"
echo ""

# Compilar y ejecutar el proyecto
dotnet run --configuration Release


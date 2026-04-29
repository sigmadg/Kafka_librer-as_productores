using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.neto.prueba.v1.model.ventas.add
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
        /// Gets or sets the Fechahora
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaHora")]
        public string? Fechahora { get; set; }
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
        /// Gets or sets the Fechainicioproceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaInicioProceso")]
        public string? Fechainicioproceso { get; set; }
        /// <summary>
        /// Gets or sets the Fechafinproceso
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("fechaFinProceso")]
        public string? Fechafinproceso { get; set; }
    }
}

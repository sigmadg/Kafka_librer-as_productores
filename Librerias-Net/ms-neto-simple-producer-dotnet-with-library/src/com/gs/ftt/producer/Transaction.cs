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


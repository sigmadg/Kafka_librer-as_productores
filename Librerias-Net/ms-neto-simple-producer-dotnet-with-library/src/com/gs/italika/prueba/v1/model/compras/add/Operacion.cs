using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.italika.prueba.v1.model.compras.add
{
    /// <summary>
    /// Generated class from Avro schema: Operacion
    /// </summary>
    public class Operacion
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

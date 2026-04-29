using System;
using System.Collections.Generic;
using System.Text.Json.Serialization;

namespace com.gs.neto.prueba.v1.model.ventas.add
{
    /// <summary>
    /// Generated class from Avro schema: VentasAdd
    /// </summary>
    public class VentasAdd
    {
        /// <summary>
        /// Gets or sets the Operation
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("operation")]
        public Operation? Operation { get; set; }
        /// <summary>
        /// Gets or sets the Transaction
        /// </summary>
        [System.Text.Json.Serialization.JsonPropertyName("transaction")]
        public Transaction? Transaction { get; set; }
    }
}

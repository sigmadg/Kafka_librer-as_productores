namespace ms_neto_simple_producer_dotnet.DTO;

public class VentasAdd
{
    public Transaccion? Transaccion { get; set; }
    public Operacion? Operacion { get; set; }
}

public class Transaccion
{
    public string? Id { get; set; }
    public string? FechaHora { get; set; }
    public string? Nombre { get; set; }
    public string? Accion { get; set; }
    public string? FechaInicioProceso { get; set; }
    public string? FechaFinProceso { get; set; }
}

public class Operacion
{
    public string? IdVenta { get; set; }
    public string? IdConciliacion { get; set; }
    public int? IdTipoOperacion { get; set; }
    public int? IdTienda { get; set; }
    public int? IdIndicadorOperacion { get; set; }
    public string? NumeroEmpleadoAutorizador { get; set; }
    public string? NumeroEmpleadoCajero { get; set; }
    public bool? FueraDeLinea { get; set; }
    public string? FechaOperacion { get; set; }
    public string? FechaRegistroCentral { get; set; }
    public string? MontoTotalVenta { get; set; }
    public string? IpTerminal { get; set; }
    public List<Pago>? Pagos { get; set; }
    public List<Articulo>? Articulos { get; set; }
}

public class Pago
{
    public int? IdTipo { get; set; }
    public string? Monto { get; set; }
    public string? Referencia { get; set; }
    public int? NumeroVales { get; set; }
    public string? ImporteRecibido { get; set; }
}

public class Articulo
{
    public string? Id { get; set; }
    public int? IdTipoDescuento { get; set; }
    public string? CodigoBarras { get; set; }
    public int? Cantidad { get; set; }
    public string? Costo { get; set; }
    public string? Ieps { get; set; }
    public string? ImporteDescuento { get; set; }
    public string? Iva { get; set; }
    public string? Precio { get; set; }
}


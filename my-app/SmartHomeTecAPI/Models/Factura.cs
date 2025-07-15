namespace SmartHomeTecAPI.Models
{
   public class Factura
    {
        public int Id { get; set; }
        public int PedidoId { get; set; }
        public Pedido Pedido { get; set; }
        public string NumeroFactura { get; set; }
        public DateTime FechaCompra { get; set; }
        public string TipoDispositivo { get; set; }
        public decimal Precio { get; set; }
    }
}

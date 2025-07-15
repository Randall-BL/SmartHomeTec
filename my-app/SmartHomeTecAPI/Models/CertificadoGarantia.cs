namespace SmartHomeTecAPI.Models
{
    public class CertificadoGarantia
    {
        public int Id { get; set; }
        public int PedidoId { get; set; }
        public Pedido Pedido { get; set; }
        public DateTime FechaCompra { get; set; }
        public DateTime FechaFinGarantia { get; set; }
        public string NombreCliente { get; set; }
        public string TipoDispositivo { get; set; }
        public string Marca { get; set; }
        public string NumeroSerie { get; set; }
    }
}

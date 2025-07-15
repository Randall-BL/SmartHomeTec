// Definimos un DTO para el request del pedido
    public class PedidoRequest
    {
        public string EmailCliente { get; set; }  // Se usará para buscar al cliente
        public string NombreDispositivo { get; set; }  // Se usará para buscar el dispositivo
    }
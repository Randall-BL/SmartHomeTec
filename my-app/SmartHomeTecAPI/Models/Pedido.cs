using System.ComponentModel.DataAnnotations.Schema;

namespace SmartHomeTecAPI.Models
{
    public class Pedido
    {
        public int Id { get; set; }  // Este sería el identificador único del pedido (PedidoId)

        public int ClienteId { get; set; }  // Llave foránea que referencia al Cliente
        public Cliente Cliente { get; set; }  // Relación con Cliente

        public int DispositivoId { get; set; }  // Llave foránea para Dispositivo
        public Dispositivo Dispositivo { get; set; }

        public DateTime Fecha { get; set; }  // Fecha de la compra

        public decimal MontoTotal { get; set; }  // Monto total de la compra

        // Puedes agregar PedidoId como un alias si lo prefieres
        [NotMapped]
        public int PedidoId => Id;  // Alias para que aparezca como PedidoId en lugar de Id
    }
}

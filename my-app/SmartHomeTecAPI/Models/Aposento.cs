namespace SmartHomeTecAPI.Models
{
    public class Aposento
    {
        public int Id { get; set; }
        public int ClienteId { get; set; }  // Llave foránea que referencia al Cliente
        public Cliente Cliente { get; set; }  // Relación con Cliente
        public string Nombre { get; set; }

        // Propiedad de navegación para dispositivos en el aposento (si es necesario)
        public ICollection<Dispositivo> Dispositivos { get; set; }
    }
}

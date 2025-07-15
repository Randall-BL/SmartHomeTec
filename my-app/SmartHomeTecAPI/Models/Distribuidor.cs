namespace SmartHomeTecAPI.Models
{
    public class Distribuidor
    {
        public int Id { get; set; }
        public string CedulaJuridica { get; set; } 
        public string Nombre { get; set; } 
        public string Region { get; set; }

        // Nuevas propiedades opcionales
        public List<string>? Dispositivos { get; set; } = new List<string>();
        public List<int>? Cantidad { get; set; } = new List<int>();
    }
}

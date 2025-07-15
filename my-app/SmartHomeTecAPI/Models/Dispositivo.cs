namespace SmartHomeTecAPI.Models
{
    public class Dispositivo
    {
        public int Id { get; set; }
        
        // Campos obligatorios u opcionales
        public string? Nombre { get; set; }   // Ahora opcional
        public string? NumeroSerie { get; set; }  // Ahora opcional
        public string? Marca { get; set; }  // Ahora opcional
        public string? Tipo { get; set; }  // Ahora opcional
        
        public float ConsumoElectrico { get; set; }

        // Propiedades opcionales
        public string? Descripcion { get; set; }  // Ahora opcional
        public string? Garantia { get; set; }  // Ahora opcional
        public string? Region { get; set; }  // Nueva propiedad opcional

        // Nueva propiedad Precio con valor predeterminado de 10
        public decimal Precio { get; set; } = 10;

        // Relación con historial de consumo y certificado de garantía
        public ICollection<HistorialConsumo> HistorialesConsumo { get; set; } = new List<HistorialConsumo>();
        public ICollection<CertificadoGarantia> CertificadosGarantia { get; set; } = new List<CertificadoGarantia>();
    }
}

namespace SmartHomeTecAPI.Models
{
    public class HistorialConsumo
    {
        public int Id { get; set; }
        public int DispositivoId { get; set; }
        public Dispositivo Dispositivo { get; set; }
        public DateTime FechaEncendido { get; set; }
        public DateTime FechaApagado { get; set; }
        public int TiempoTotal { get; set; } // En minutos o en horas
    }
}

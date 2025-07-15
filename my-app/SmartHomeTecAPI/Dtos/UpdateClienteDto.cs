namespace SmartHomeTecAPI.Dtos
{
    public class UpdateClienteDto
    {
        public string Nombre { get; set; }
        public string? Apellidos { get; set; } // Ahora opcional
        public string? Contraseña { get; set; } // Ahora opcional
        public string? Region { get; set; } // Ahora opcional
        public string? Direccion { get; set; } // Ahora opcional
    }
}

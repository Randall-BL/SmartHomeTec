using System.Collections.Generic;
using SmartHomeTecAPI.Models;

namespace SmartHomeTecAPI.Models
{
    public class Cliente
    {
        public int Id { get; set; }
        public string Nombre { get; set; }
        public string? Apellidos { get; set; }  // Permite nulos
        public string Email { get; set; }
        public string? Contraseña { get; set; } // Permite nulos
        public string? Region { get; set; }     // Permite nulos
        public string? Direccion { get; set; }  // Permite nulos
        // Propiedades opcionales
        public ICollection<Dispositivo> Dispositivos { get; set; } = new List<Dispositivo>();
        public ICollection<Aposento> Aposentos { get; set; } = new List<Aposento>();
        public ICollection<Pedido> Pedidos { get; set; } = new List<Pedido>();
        
        // Nueva propiedad para reportes de consumo
        public ICollection<ReporteConsumo> Reportes { get; set; } = new List<ReporteConsumo>();
    }
}


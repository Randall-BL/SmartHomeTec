using System.Collections.Generic;
using System.ComponentModel.DataAnnotations.Schema;
using SmartHomeTecAPI.Models;

public class ReporteConsumo
{
    public int Id { get; set; }
    public string TipoDispositivo { get; set; }
    public float ConsumoMensual { get; set; }
    public int ClienteId { get; set; }

    [ForeignKey("ClienteId")]
    public virtual Cliente? Cliente { get; set; }  // Propiedad Cliente opcional

    public ICollection<PeriodoConsumo> PeriodosDeMayorUso { get; set; } = new List<PeriodoConsumo>();
}

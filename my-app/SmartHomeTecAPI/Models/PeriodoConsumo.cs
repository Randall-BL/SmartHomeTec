using System.ComponentModel.DataAnnotations.Schema;

public class PeriodoConsumo
{
    public int Id { get; set; }
    public string Periodo { get; set; }
    public float Consumo { get; set; }
    public int ReporteConsumoId { get; set; }

    [ForeignKey("ReporteConsumoId")]
    public virtual ReporteConsumo? ReporteConsumo { get; set; }  // Propiedad ReporteConsumo opcional
}

using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Models;

namespace SmartHomeTecAPI.Data
{
    public class AppDbContext : DbContext
    {
        public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

        // DbSets: Definen las tablas en la base de datos
        public DbSet<Cliente> Clientes { get; set; }
        public DbSet<Aposento> Aposentos { get; set; }
        public DbSet<Dispositivo> Dispositivos { get; set; }
        public DbSet<Pedido> Pedidos { get; set; }
        public DbSet<Factura> Facturas { get; set; }
        public DbSet<CertificadoGarantia> CertificadosGarantia { get; set; }
        public DbSet<HistorialConsumo> HistorialConsumos { get; set; }
        public DbSet<Administrador> Administradores { get; set; }
        public DbSet<Distribuidor> Distribuidores { get; set; } // Nuevo DbSet para Distribuidores
        public DbSet<ReporteConsumo> ReportesConsumo { get; set; }
        public DbSet<PeriodoConsumo> PeriodosConsumo { get; set; }


        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            // Relación 1 a muchos: Cliente -> Aposentos
            modelBuilder.Entity<Aposento>()
                .HasOne(a => a.Cliente)
                .WithMany(c => c.Aposentos)
                .HasForeignKey(a => a.ClienteId);

            // Relación 1 a muchos: Cliente -> Pedidos
            modelBuilder.Entity<Pedido>()
                .HasOne(p => p.Cliente)
                .WithMany(c => c.Pedidos)
                .HasForeignKey(p => p.ClienteId);

            // Relación 1 a 1: Pedido -> Dispositivo
            modelBuilder.Entity<Pedido>()
                .HasOne(p => p.Dispositivo)
                .WithMany()
                .HasForeignKey(p => p.DispositivoId);

            // Relación 1 a 1: Factura -> Pedido
            modelBuilder.Entity<Factura>()
                .HasOne(f => f.Pedido)
                .WithMany()
                .HasForeignKey(f => f.PedidoId);

            // Relación 1 a 1: CertificadoGarantia -> Pedido
            modelBuilder.Entity<CertificadoGarantia>()
                .HasOne(cg => cg.Pedido)
                .WithMany()
                .HasForeignKey(cg => cg.PedidoId);

            // Relación 1 a muchos: Dispositivo -> HistorialConsumo
            modelBuilder.Entity<HistorialConsumo>()
                .HasOne(hc => hc.Dispositivo)
                .WithMany(d => d.HistorialesConsumo)
                .HasForeignKey(hc => hc.DispositivoId);

            // Relación 1 a muchos: Cliente -> ReportesConsumo
            modelBuilder.Entity<ReporteConsumo>()
                .HasOne(r => r.Cliente)
                .WithMany(c => c.Reportes)
                .HasForeignKey(r => r.ClienteId);

            // Relación 1 a muchos: ReporteConsumo -> PeriodosConsumo
            modelBuilder.Entity<PeriodoConsumo>()
                .HasOne(p => p.ReporteConsumo)
                .WithMany(r => r.PeriodosDeMayorUso)
                .HasForeignKey(p => p.ReporteConsumoId);
        }

    }
}

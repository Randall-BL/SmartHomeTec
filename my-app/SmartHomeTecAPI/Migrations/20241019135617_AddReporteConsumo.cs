using Microsoft.EntityFrameworkCore.Migrations;
using Npgsql.EntityFrameworkCore.PostgreSQL.Metadata;

#nullable disable

namespace SmartHomeTecAPI.Migrations
{
    /// <inheritdoc />
    public partial class AddReporteConsumo : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateTable(
                name: "ReporteConsumo",
                columns: table => new
                {
                    Id = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    TipoDispositivo = table.Column<string>(type: "text", nullable: false),
                    ConsumoMensual = table.Column<float>(type: "real", nullable: false),
                    ClienteId = table.Column<int>(type: "integer", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_ReporteConsumo", x => x.Id);
                    table.ForeignKey(
                        name: "FK_ReporteConsumo_Clientes_ClienteId",
                        column: x => x.ClienteId,
                        principalTable: "Clientes",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "PeriodoConsumo",
                columns: table => new
                {
                    Id = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Periodo = table.Column<string>(type: "text", nullable: false),
                    Consumo = table.Column<float>(type: "real", nullable: false),
                    ReporteConsumoId = table.Column<int>(type: "integer", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_PeriodoConsumo", x => x.Id);
                    table.ForeignKey(
                        name: "FK_PeriodoConsumo_ReporteConsumo_ReporteConsumoId",
                        column: x => x.ReporteConsumoId,
                        principalTable: "ReporteConsumo",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateIndex(
                name: "IX_PeriodoConsumo_ReporteConsumoId",
                table: "PeriodoConsumo",
                column: "ReporteConsumoId");

            migrationBuilder.CreateIndex(
                name: "IX_ReporteConsumo_ClienteId",
                table: "ReporteConsumo",
                column: "ClienteId");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropTable(
                name: "PeriodoConsumo");

            migrationBuilder.DropTable(
                name: "ReporteConsumo");
        }
    }
}

using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace SmartHomeTecAPI.Migrations
{
    /// <inheritdoc />
    public partial class AddReporteConsumoRelaciones : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_PeriodoConsumo_ReporteConsumo_ReporteConsumoId",
                table: "PeriodoConsumo");

            migrationBuilder.DropForeignKey(
                name: "FK_ReporteConsumo_Clientes_ClienteId",
                table: "ReporteConsumo");

            migrationBuilder.DropPrimaryKey(
                name: "PK_ReporteConsumo",
                table: "ReporteConsumo");

            migrationBuilder.DropPrimaryKey(
                name: "PK_PeriodoConsumo",
                table: "PeriodoConsumo");

            migrationBuilder.RenameTable(
                name: "ReporteConsumo",
                newName: "ReportesConsumo");

            migrationBuilder.RenameTable(
                name: "PeriodoConsumo",
                newName: "PeriodosConsumo");

            migrationBuilder.RenameIndex(
                name: "IX_ReporteConsumo_ClienteId",
                table: "ReportesConsumo",
                newName: "IX_ReportesConsumo_ClienteId");

            migrationBuilder.RenameIndex(
                name: "IX_PeriodoConsumo_ReporteConsumoId",
                table: "PeriodosConsumo",
                newName: "IX_PeriodosConsumo_ReporteConsumoId");

            migrationBuilder.AddPrimaryKey(
                name: "PK_ReportesConsumo",
                table: "ReportesConsumo",
                column: "Id");

            migrationBuilder.AddPrimaryKey(
                name: "PK_PeriodosConsumo",
                table: "PeriodosConsumo",
                column: "Id");

            migrationBuilder.AddForeignKey(
                name: "FK_PeriodosConsumo_ReportesConsumo_ReporteConsumoId",
                table: "PeriodosConsumo",
                column: "ReporteConsumoId",
                principalTable: "ReportesConsumo",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_ReportesConsumo_Clientes_ClienteId",
                table: "ReportesConsumo",
                column: "ClienteId",
                principalTable: "Clientes",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_PeriodosConsumo_ReportesConsumo_ReporteConsumoId",
                table: "PeriodosConsumo");

            migrationBuilder.DropForeignKey(
                name: "FK_ReportesConsumo_Clientes_ClienteId",
                table: "ReportesConsumo");

            migrationBuilder.DropPrimaryKey(
                name: "PK_ReportesConsumo",
                table: "ReportesConsumo");

            migrationBuilder.DropPrimaryKey(
                name: "PK_PeriodosConsumo",
                table: "PeriodosConsumo");

            migrationBuilder.RenameTable(
                name: "ReportesConsumo",
                newName: "ReporteConsumo");

            migrationBuilder.RenameTable(
                name: "PeriodosConsumo",
                newName: "PeriodoConsumo");

            migrationBuilder.RenameIndex(
                name: "IX_ReportesConsumo_ClienteId",
                table: "ReporteConsumo",
                newName: "IX_ReporteConsumo_ClienteId");

            migrationBuilder.RenameIndex(
                name: "IX_PeriodosConsumo_ReporteConsumoId",
                table: "PeriodoConsumo",
                newName: "IX_PeriodoConsumo_ReporteConsumoId");

            migrationBuilder.AddPrimaryKey(
                name: "PK_ReporteConsumo",
                table: "ReporteConsumo",
                column: "Id");

            migrationBuilder.AddPrimaryKey(
                name: "PK_PeriodoConsumo",
                table: "PeriodoConsumo",
                column: "Id");

            migrationBuilder.AddForeignKey(
                name: "FK_PeriodoConsumo_ReporteConsumo_ReporteConsumoId",
                table: "PeriodoConsumo",
                column: "ReporteConsumoId",
                principalTable: "ReporteConsumo",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_ReporteConsumo_Clientes_ClienteId",
                table: "ReporteConsumo",
                column: "ClienteId",
                principalTable: "Clientes",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);
        }
    }
}

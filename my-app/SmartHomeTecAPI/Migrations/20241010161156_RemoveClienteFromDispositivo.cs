using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace SmartHomeTecAPI.Migrations
{
    /// <inheritdoc />
    public partial class RemoveClienteFromDispositivo : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_Dispositivos_Clientes_ClienteId",
                table: "Dispositivos");

            migrationBuilder.DropColumn(
                name: "TiempoGarantia",
                table: "Dispositivos");

            migrationBuilder.RenameColumn(
                name: "Descripcion",
                table: "Dispositivos",
                newName: "Nombre");

            migrationBuilder.AlterColumn<int>(
                name: "ClienteId",
                table: "Dispositivos",
                type: "integer",
                nullable: true,
                oldClrType: typeof(int),
                oldType: "integer");

            migrationBuilder.AddColumn<int>(
                name: "DispositivoId",
                table: "CertificadosGarantia",
                type: "integer",
                nullable: true);

            migrationBuilder.CreateIndex(
                name: "IX_CertificadosGarantia_DispositivoId",
                table: "CertificadosGarantia",
                column: "DispositivoId");

            migrationBuilder.AddForeignKey(
                name: "FK_CertificadosGarantia_Dispositivos_DispositivoId",
                table: "CertificadosGarantia",
                column: "DispositivoId",
                principalTable: "Dispositivos",
                principalColumn: "Id");

            migrationBuilder.AddForeignKey(
                name: "FK_Dispositivos_Clientes_ClienteId",
                table: "Dispositivos",
                column: "ClienteId",
                principalTable: "Clientes",
                principalColumn: "Id");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_CertificadosGarantia_Dispositivos_DispositivoId",
                table: "CertificadosGarantia");

            migrationBuilder.DropForeignKey(
                name: "FK_Dispositivos_Clientes_ClienteId",
                table: "Dispositivos");

            migrationBuilder.DropIndex(
                name: "IX_CertificadosGarantia_DispositivoId",
                table: "CertificadosGarantia");

            migrationBuilder.DropColumn(
                name: "DispositivoId",
                table: "CertificadosGarantia");

            migrationBuilder.RenameColumn(
                name: "Nombre",
                table: "Dispositivos",
                newName: "Descripcion");

            migrationBuilder.AlterColumn<int>(
                name: "ClienteId",
                table: "Dispositivos",
                type: "integer",
                nullable: false,
                defaultValue: 0,
                oldClrType: typeof(int),
                oldType: "integer",
                oldNullable: true);

            migrationBuilder.AddColumn<TimeSpan>(
                name: "TiempoGarantia",
                table: "Dispositivos",
                type: "interval",
                nullable: false,
                defaultValue: new TimeSpan(0, 0, 0, 0, 0));

            migrationBuilder.AddForeignKey(
                name: "FK_Dispositivos_Clientes_ClienteId",
                table: "Dispositivos",
                column: "ClienteId",
                principalTable: "Clientes",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);
        }
    }
}

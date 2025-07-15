using System.Collections.Generic;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace SmartHomeTecAPI.Migrations
{
    /// <inheritdoc />
    public partial class UpdateDistribuidorModel : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<List<int>>(
                name: "Cantidad",
                table: "Distribuidores",
                type: "integer[]",
                nullable: true);

            migrationBuilder.AddColumn<List<string>>(
                name: "Dispositivos",
                table: "Distribuidores",
                type: "text[]",
                nullable: true);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropColumn(
                name: "Cantidad",
                table: "Distribuidores");

            migrationBuilder.DropColumn(
                name: "Dispositivos",
                table: "Distribuidores");
        }
    }
}

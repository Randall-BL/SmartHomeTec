using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace SmartHomeTecAPI.Migrations
{
    /// <inheritdoc />
    public partial class AddPrecioToDispositivo : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<decimal>(
                name: "Precio",
                table: "Dispositivos",
                type: "numeric",
                nullable: false,
                defaultValue: 0m);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropColumn(
                name: "Precio",
                table: "Dispositivos");
        }
    }
}

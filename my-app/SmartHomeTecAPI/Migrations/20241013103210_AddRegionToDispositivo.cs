using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace SmartHomeTecAPI.Migrations
{
    /// <inheritdoc />
    public partial class AddRegionToDispositivo : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<string>(
                name: "Region",
                table: "Dispositivos",
                type: "text",
                nullable: true);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropColumn(
                name: "Region",
                table: "Dispositivos");
        }
    }
}

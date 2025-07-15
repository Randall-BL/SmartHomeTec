using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using System.Text.Json.Serialization;
using Npgsql;

var builder = WebApplication.CreateBuilder(args);

// Configuración de la base de datos PostgreSQL
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseNpgsql(builder.Configuration.GetConnectionString("DefaultConnection")));

// Manejo de ciclos de referencia en las respuestas JSON
builder.Services.AddControllers().AddJsonOptions(options =>
{
    options.JsonSerializerOptions.ReferenceHandler = ReferenceHandler.IgnoreCycles;
    options.JsonSerializerOptions.WriteIndented = true; // Para que sea más legible en los responses
});

// Agregar Swagger para la documentación de la API
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// Configuración de CORS para permitir solicitudes desde la aplicación Angular y el emulador de Android
builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowMobileApp",
        builder => builder.WithOrigins("http://localhost:4200", "http://10.0.2.2", "http://192.168.0.0/16") // Permitir Angular, Android Emulator y dispositivos en la misma red local
                          .AllowAnyHeader()
                          .AllowAnyMethod()
                          .AllowCredentials());  // Agrega AllowCredentials 
});

// Logging adicional para ver las solicitudes entrantes y sus métodos
builder.Services.AddLogging();

var app = builder.Build();

// Configurar middleware para Swagger solo en el entorno de desarrollo
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

// Usar CORS antes de los otros middlewares
app.UseCors("AllowMobileApp");

// Middleware para redirigir a HTTPS
app.UseHttpsRedirection();

// Middleware para agregar logging de solicitudes
app.Use(async (context, next) =>
{
    var logger = app.Services.GetRequiredService<ILogger<Program>>();
    logger.LogInformation("Request: {method} {url}", context.Request.Method, context.Request.Path);
    await next();
});

// Middleware para la autorización
app.UseAuthorization();

// Middleware para el manejo de excepciones globales (opcional)
app.UseExceptionHandler("/error");

// Mapeo de controladores
app.MapControllers();

// Manejo de errores a nivel de servidor
app.Map("/error", (HttpContext httpContext) =>
{
    return Results.Problem("Ocurrió un error en el servidor.");
});

// Iniciar la aplicación
app.Run();

using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using SmartHomeTecAPI.Models;
using SmartHomeTecAPI.Dtos;
using Microsoft.Extensions.Logging;
using System;

namespace SmartHomeTecAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class ClientesController : ControllerBase
    {
        private readonly AppDbContext _context;
        private readonly ILogger<ClientesController> _logger;

        public ClientesController(AppDbContext context, ILogger<ClientesController> logger)
        {
            _context = context;
            _logger = logger;
        }

        // GET: api/Clientes
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Cliente>>> GetClientes()
        {
            return await _context.Clientes.ToListAsync();
        }

        // GET: api/Clientes/5
        [HttpGet("{id}")]
        public async Task<ActionResult<Cliente>> GetCliente(int id)
        {
            var cliente = await _context.Clientes
                .Include(c => c.Reportes)
                .ThenInclude(r => r.PeriodosDeMayorUso)
                .Include(c => c.Dispositivos)
                .FirstOrDefaultAsync(c => c.Id == id);

            if (cliente == null)
            {
                return NotFound();
            }

            return cliente;
        }

        // GET: api/Clientes/stats/average-devices
        [HttpGet("stats/average-devices")]
        public async Task<ActionResult<double>> GetAverageDevicesPerUser()
        {
            var averageDevices = await _context.Clientes
                .Where(c => c.Reportes.Any())
                .AverageAsync(c => c.Reportes.Count);

            return Ok(averageDevices);
        }

        // GET: api/Clientes/stats/total-devices
        [HttpGet("stats/total-devices")]
        public async Task<ActionResult<int>> GetTotalDevices()
        {
            var totalDevices = await _context.ReportesConsumo.CountAsync(r => r.ClienteId != null);

            return Ok(totalDevices);
        }

        // GET: api/Clientes/stats/total-devices-by-region
        [HttpGet("stats/total-devices-by-region")]
        public async Task<ActionResult<IEnumerable<object>>> GetTotalDevicesByRegion()
        {
            var devicesByRegion = await _context.Clientes
                .GroupBy(c => c.Region)
                .Select(g => new { Region = g.Key, TotalDevices = g.Sum(c => c.Reportes.Count) })
                .ToListAsync();

            return Ok(devicesByRegion);
        }

        // GET: api/Clientes/stats/devices-list
        [HttpGet("stats/devices-list")]
        public async Task<ActionResult<IEnumerable<object>>> GetDevicesList()
        {
            var devicesList = await _context.ReportesConsumo
                .Include(r => r.Cliente)
                .Select(r => new
                {
                    r.Id,
                    r.TipoDispositivo,
                    r.ConsumoMensual,
                    IsAssignedToUser = r.ClienteId != null,
                    AssignedToUserName = r.ClienteId != null ? r.Cliente.Nombre : "No asignado"
                })
                .ToListAsync();

            return Ok(devicesList);
        }

        // PUT: api/Clientes/5/reportes
        [HttpPut("{id}/reportes")]
        public async Task<IActionResult> PutReportes(int id, [FromBody] List<ReporteConsumo> reportes)
        {
            var existingCliente = await _context.Clientes.Include(c => c.Reportes).FirstOrDefaultAsync(c => c.Id == id);
            if (existingCliente == null)
            {
                return NotFound();
            }

            // Actualizar la lista de reportes del cliente
            existingCliente.Reportes = reportes;

            // Marca el cliente como modificado
            _context.Entry(existingCliente).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!ClienteExists(id))
                {
                    return NotFound();
                }
                else
                {
                    throw;
                }
            }

            return NoContent();
        }

        // POST: api/Clientes/reportes
        [HttpPost("reportes")]
        public async Task<IActionResult> PostReportes([FromQuery] string email, [FromBody] List<ReporteConsumo> reportes)
        {
            Console.WriteLine($"Iniciando PostReportes con email: {email}");

            var existingCliente = await _context.Clientes.Include(c => c.Reportes).FirstOrDefaultAsync(c => c.Email == email);
            if (existingCliente == null)
            {
                Console.WriteLine($"Cliente no encontrado con email: {email}");
                return NotFound();
            }

            foreach (var reporte in reportes)
            {
                // Asignar el cliente al reporte
                reporte.ClienteId = existingCliente.Id;
                reporte.Cliente = existingCliente;
                Console.WriteLine($"Asignado ClienteId: {existingCliente.Id} al reporte");

                // Establecer la relación entre ReporteConsumo y PeriodoConsumo
                foreach (var periodo in reporte.PeriodosDeMayorUso)
                {
                    periodo.ReporteConsumo = reporte;
                    Console.WriteLine($"Asignado ReporteConsumo al periodo {periodo.Periodo}");
                }

                _context.ReportesConsumo.Add(reporte);
            }

            try
            {
                await _context.SaveChangesAsync();
                Console.WriteLine($"Reportes guardados exitosamente para ClienteId: {existingCliente.Id}");
            }
            catch (DbUpdateConcurrencyException ex)
            {
                Console.WriteLine($"Error de concurrencia al guardar los reportes para ClienteId: {existingCliente.Id}: {ex.Message}");
                if (!ClienteExists(existingCliente.Id))
                {
                    return NotFound();
                }
                else
                {
                    throw;
                }
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Error desconocido al guardar los reportes: {ex.Message}");
                return StatusCode(500, "Error interno del servidor");
            }

            return CreatedAtAction(nameof(GetCliente), new { id = existingCliente.Id }, reportes);
        }

        // GET: api/Clientes/reportes?email=cliente@example.com
        [HttpGet("reportes")]
        public async Task<ActionResult<IEnumerable<ReporteConsumo>>> GetReportes([FromQuery] string email)
        {
            var cliente = await _context.Clientes
                .Include(c => c.Reportes)
                .ThenInclude(r => r.PeriodosDeMayorUso)
                .FirstOrDefaultAsync(c => c.Email == email);

            if (cliente == null)
            {
                return NotFound();
            }

            return Ok(cliente.Reportes);
        }

        // PUT: api/Clientes/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutCliente(int id, UpdateClienteDto clienteDto)
        {
            var existingCliente = await _context.Clientes.FindAsync(id);
            if (existingCliente == null)
            {
                return NotFound();
            }

            // No permitir modificar el email
            if (!string.IsNullOrEmpty(clienteDto.Nombre))
            {
                existingCliente.Nombre = clienteDto.Nombre;
            }

            if (!string.IsNullOrEmpty(clienteDto.Apellidos))
            {
                existingCliente.Apellidos = clienteDto.Apellidos;
            }

            if (!string.IsNullOrEmpty(clienteDto.Contraseña))
            {
                existingCliente.Contraseña = clienteDto.Contraseña;
            }

            if (!string.IsNullOrEmpty(clienteDto.Region))
            {
                existingCliente.Region = clienteDto.Region;
            }

            if (!string.IsNullOrEmpty(clienteDto.Direccion))
            {
                existingCliente.Direccion = clienteDto.Direccion;
            }

            // Marca el cliente como modificado
            _context.Entry(existingCliente).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!ClienteExists(id))
                {
                    return NotFound();
                }
                else
                {
                    throw;
                }
            }

            return NoContent();
        }

        // POST: api/Clientes
        [HttpPost]
        public async Task<ActionResult<Cliente>> PostCliente(Cliente cliente)
        {
            // Asegurar que las propiedades de navegación no sean nulas
            if (cliente.Pedidos == null)
            {
                cliente.Pedidos = new List<Pedido>();
            }

            if (cliente.Aposentos == null)
            {
                cliente.Aposentos = new List<Aposento>();
            }

            if (cliente.Dispositivos == null)
            {
                cliente.Dispositivos = new List<Dispositivo>();
            }

            if (cliente.Reportes == null)
            {
                cliente.Reportes = new List<ReporteConsumo>();
            }

            _context.Clientes.Add(cliente);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetCliente), new { id = cliente.Id }, cliente);
        }

        [HttpPost("login")]
        public IActionResult Login([FromBody] LoginRequest loginRequest)
        {
            var cliente = _context.Clientes.FirstOrDefault(c => c.Email == loginRequest.Email);

            if (cliente == null)
            {
                return NotFound(new { message = "Cliente no encontrado" });
            }

            // Validar la contraseña (puedes cambiar esta lógica para utilizar hash de contraseñas)
            if (cliente.Contraseña != loginRequest.Password)
            {
                return Unauthorized(new { message = "Contraseña incorrecta" });
            }

            // Inicio de sesión exitoso
            return Ok(cliente);  // Devuelve el cliente o token de sesión
        }

        // DELETE: api/Clientes/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteCliente(int id)
        {
            var cliente = await _context.Clientes.FindAsync(id);
            if (cliente == null)
            {
                return NotFound();
            }

            _context.Clientes.Remove(cliente);
            await _context.SaveChangesAsync();

            return NoContent();
        }

        private bool ClienteExists(int id)
        {
            return _context.Clientes.Any(e => e.Id == id);
        }

        [HttpGet("verificarEmail")]
        public IActionResult VerificarEmail(string email)
        {
            // Buscar si existe un cliente con el email proporcionado
            var cliente = _context.Clientes.FirstOrDefault(c => c.Email == email);

            // Si el correo ya está registrado, retornar un conflicto
            if (cliente != null)
            {
                return Conflict(new { message = "El correo ya está registrado." });
            }

            // Si el correo no está registrado, retornar OK
            return Ok(new { message = "El correo está disponible." });
        }
    }
}

public class LoginRequest
{
    public string Email { get; set; }
    public string Password { get; set; }
}

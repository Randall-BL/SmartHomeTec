using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using SmartHomeTecAPI.Models;
using System.Linq;
using System.Threading.Tasks;
using System.Collections.Generic;

namespace SmartHomeTecAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class DispositivosController : ControllerBase
    {
        private readonly AppDbContext _context;

        public DispositivosController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/Dispositivos
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Dispositivo>>> GetDispositivos()
        {
            return await _context.Dispositivos.ToListAsync();
        }

        // GET: api/Dispositivos/5
        [HttpGet("{id}")]
        public async Task<ActionResult<Dispositivo>> GetDispositivo(int id)
        {
            var dispositivo = await _context.Dispositivos.FindAsync(id);

            if (dispositivo == null)
            {
                return NotFound();
            }

            return dispositivo;
        }

        // POST: api/Dispositivos
        [HttpPost]
        public async Task<ActionResult<Dispositivo>> PostDispositivo(Dispositivo dispositivo)
        {
            _context.Dispositivos.Add(dispositivo);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetDispositivo), new { id = dispositivo.Id }, dispositivo);
        }

        // PUT: api/Dispositivos/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutDispositivo(int id, Dispositivo dispositivo)
        {
            if (id != dispositivo.Id)
            {
                return BadRequest();
            }

            _context.Entry(dispositivo).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!_context.Dispositivos.Any(e => e.Id == id))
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

        // PUT para actualizar descripción y garantía por tipo de dispositivo
        [HttpPut("updateByTipo/{tipo}")]
        public async Task<IActionResult> UpdateDescripcionGarantia(string tipo, [FromBody] Dispositivo dispositivoActualizado)
        {
            // Buscar todos los dispositivos por tipo
            var dispositivos = await _context.Dispositivos.Where(d => d.Tipo == tipo).ToListAsync();

            if (!dispositivos.Any())
            {
                return NotFound(new { message = "No se encontraron dispositivos con el tipo especificado." });
            }

            // Actualizar la descripción y la garantía para todos los dispositivos encontrados
            foreach (var dispositivo in dispositivos)
            {
                if (!string.IsNullOrWhiteSpace(dispositivoActualizado.Descripcion))
                {
                    dispositivo.Descripcion = dispositivoActualizado.Descripcion;
                }

                if (!string.IsNullOrWhiteSpace(dispositivoActualizado.Garantia))
                {
                    dispositivo.Garantia = dispositivoActualizado.Garantia;
                }
            }

            try
            {
                await _context.SaveChangesAsync(); // Guardar todos los cambios
            }
            catch (DbUpdateConcurrencyException)
            {
                return StatusCode(500, new { message = "Error al actualizar los datos de los dispositivos." });
            }

            return Ok(new { message = "Los datos de los dispositivos fueron actualizados correctamente." });
        }

        // DELETE: api/Dispositivos/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteDispositivo(int id)
        {
            var dispositivo = await _context.Dispositivos.FindAsync(id);
            if (dispositivo == null)
            {
                return NotFound();
            }

            _context.Dispositivos.Remove(dispositivo);
            await _context.SaveChangesAsync();

            return NoContent();
        }

        // GET: api/Dispositivos/verificarNombre?nombre=Televisión
        [HttpGet("verificarNombre")]
        public IActionResult VerificarNombre(string nombre)
        {
            var dispositivo = _context.Dispositivos.FirstOrDefault(d => d.Nombre == nombre);
            if (dispositivo != null)
            {
                return Conflict(new { message = "El nombre del dispositivo ya está registrado." });
            }
            return Ok(new { message = "El nombre está disponible." });
        }

        // GET: api/Dispositivos/verificarSerie?numeroserie=12345678
        [HttpGet("verificarSerie")]
        public IActionResult VerificarSerie(string numeroserie)
        {
            var dispositivo = _context.Dispositivos.FirstOrDefault(d => d.NumeroSerie == numeroserie);
            if (dispositivo != null)
            {
                return Conflict(new { message = "El número de serie ya está registrado." });
            }
            return Ok(new { message = "El número de serie está disponible." });
        }

        // GET: api/Dispositivos/bytipo/{tipo}
        [HttpGet("bytipo/{tipo}")]
        public IActionResult VerificarTipo(string tipo)
        {
            var dispositivo = _context.Dispositivos.FirstOrDefault(d => d.Tipo == tipo);
            if (dispositivo != null)
            {
                return Ok(dispositivo); // Devuelve el dispositivo completo
            }
            return NotFound(new { message = "El tipo de dispositivo no está registrado." });
        }

        // GET: api/Dispositivos/byRegion/{region}
        [HttpGet("byRegion/{region}")]
        public async Task<ActionResult<IEnumerable<Dispositivo>>> GetDispositivosByRegion(string region)
        {
            var dispositivos = await _context.Dispositivos.Where(d => d.Region == region).ToListAsync();

            if (dispositivos == null || dispositivos.Count == 0)
            {
                return NotFound(new { message = "No se encontraron dispositivos en la región especificada." });
            }

            return Ok(dispositivos);
        }
    }
}

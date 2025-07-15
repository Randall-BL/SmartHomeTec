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
    public class DistribuidoresController : ControllerBase
    {
        private readonly AppDbContext _context;

        public DistribuidoresController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/Distribuidores
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Distribuidor>>> GetDistribuidores()
        {
            return await _context.Distribuidores.ToListAsync();
        }

        // GET: api/Distribuidores/5
        [HttpGet("{id}")]
        public async Task<ActionResult<Distribuidor>> GetDistribuidor(int id)
        {
            var distribuidor = await _context.Distribuidores.FindAsync(id);

            if (distribuidor == null)
            {
                return NotFound();
            }

            return distribuidor;
        }

        // POST: api/Distribuidores
        [HttpPost]
        public async Task<ActionResult<Distribuidor>> PostDistribuidor(Distribuidor distribuidor)
        {
            // Verificar si la cédula jurídica ya está registrada
            var distribuidorExistente = await _context.Distribuidores
                .FirstOrDefaultAsync(d => d.CedulaJuridica == distribuidor.CedulaJuridica);

            if (distribuidorExistente != null)
            {
                return Conflict(new { message = "La cédula jurídica ya está registrada." });
            }

            _context.Distribuidores.Add(distribuidor);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetDistribuidor), new { id = distribuidor.Id }, distribuidor);
        }

        // PUT: api/Distribuidores/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutDistribuidor(int id, Distribuidor distribuidor)
        {
            if (id != distribuidor.Id)
            {
                return BadRequest();
            }

            var distribuidorExistente = await _context.Distribuidores.FindAsync(id);
            if (distribuidorExistente == null)
            {
                return NotFound();
            }

            // Actualizar los datos del distribuidor
            distribuidorExistente.CedulaJuridica = distribuidor.CedulaJuridica ?? distribuidorExistente.CedulaJuridica;
            distribuidorExistente.Nombre = distribuidor.Nombre ?? distribuidorExistente.Nombre;
            distribuidorExistente.Region = distribuidor.Region ?? distribuidorExistente.Region;
            distribuidorExistente.Dispositivos = distribuidor.Dispositivos ?? distribuidorExistente.Dispositivos;
            distribuidorExistente.Cantidad = distribuidor.Cantidad ?? distribuidorExistente.Cantidad;

            _context.Entry(distribuidorExistente).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!_context.Distribuidores.Any(e => e.Id == id))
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


        // DELETE: api/Distribuidores/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteDistribuidor(int id)
        {
            var distribuidor = await _context.Distribuidores.FindAsync(id);
            if (distribuidor == null)
            {
                return NotFound();
            }

            _context.Distribuidores.Remove(distribuidor);
            await _context.SaveChangesAsync();

            return NoContent();
        }

        // GET: api/Distribuidores/verificarCedula?cedula=305270207
        [HttpGet("verificarCedula")]
        public IActionResult VerificarCedula(string cedula)
        {
            if (string.IsNullOrWhiteSpace(cedula))
            {
                return BadRequest(new { message = "El campo cédula jurídica es requerido." });
            }

            var distribuidor = _context.Distribuidores.FirstOrDefault(d => d.CedulaJuridica == cedula);
            if (distribuidor != null)
            {
                return Conflict(new { message = "La cédula jurídica ya está registrada." });
            }
            return Ok(new { message = "La cédula está disponible." });
        }
        // GET: api/Distribuidores/verificarNombre?nombre=DistribuidorXYZ
        [HttpGet("verificarNombre")]
        public IActionResult VerificarDistribuidorPorNombre(string nombre)
        {
            if (string.IsNullOrWhiteSpace(nombre))
            {
                return BadRequest(new { message = "El nombre del distribuidor es requerido." });
            }

            var distribuidor = _context.Distribuidores.FirstOrDefault(d => d.Nombre == nombre);

            if (distribuidor != null)
            {
                return Ok(distribuidor);
            }
            else
            {
                return NotFound(new { message = "Distribuidor no encontrado." });
            }
        }
        
      // GET: api/Distribuidores/productos
            [HttpGet("productos")]
        public async Task<ActionResult<IEnumerable<object>>> GetDistribuidoresConProductos()
        {
            var distribuidores = await _context.Distribuidores
                .Select(d => new 
                {
                    d.Id, // Asegúrate de devolver el Id aquí
                    d.Nombre,
                    d.Region,
                    d.Dispositivos,
                    d.Cantidad
                }).ToListAsync();

            return Ok(distribuidores);
        }
       [HttpPut("reducirCantidad/{distribuidorId}/{nombreProducto}")]
        public async Task<IActionResult> ReducirCantidadProducto(int distribuidorId, string nombreProducto)
        {
            var distribuidor = await _context.Distribuidores.FindAsync(distribuidorId);

            if (distribuidor == null)
            {
                return NotFound(new { message = "Distribuidor no encontrado." });
            }

            // Buscar el índice del producto en la lista de dispositivos
            var index = distribuidor.Dispositivos?.IndexOf(nombreProducto);
            if (index == -1 || index == null || distribuidor.Cantidad[index.Value] <= 0)
            {
                return BadRequest(new { message = "El producto no existe o no hay suficiente cantidad." });
            }

            // Reducir la cantidad
            distribuidor.Cantidad[index.Value]--;

            // Guardar los cambios en la base de datos
            _context.Entry(distribuidor).State = EntityState.Modified;
            await _context.SaveChangesAsync();

            return Ok(new { message = "Cantidad reducida con éxito." });
        }
    }
}

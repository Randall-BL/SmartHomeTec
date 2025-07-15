using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using SmartHomeTecAPI.Models;

namespace SmartHomeTecAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class HistorialConsumoController : ControllerBase
    {
        private readonly AppDbContext _context;

        public HistorialConsumoController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/HistorialConsumo
        [HttpGet]
        public async Task<ActionResult<IEnumerable<HistorialConsumo>>> GetHistorialConsumos()
        {
            return await _context.HistorialConsumos.Include(hc => hc.Dispositivo).ToListAsync();
        }

        // GET: api/HistorialConsumo/5
        [HttpGet("{id}")]
        public async Task<ActionResult<HistorialConsumo>> GetHistorialConsumo(int id)
        {
            var historialConsumo = await _context.HistorialConsumos.Include(hc => hc.Dispositivo).FirstOrDefaultAsync(hc => hc.Id == id);

            if (historialConsumo == null)
            {
                return NotFound();
            }

            return historialConsumo;
        }

        // POST: api/HistorialConsumo
        [HttpPost]
        public async Task<ActionResult<HistorialConsumo>> PostHistorialConsumo(HistorialConsumo historialConsumo)
        {
            _context.HistorialConsumos.Add(historialConsumo);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetHistorialConsumo), new { id = historialConsumo.Id }, historialConsumo);
        }

        // PUT: api/HistorialConsumo/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutHistorialConsumo(int id, HistorialConsumo historialConsumo)
        {
            if (id != historialConsumo.Id)
            {
                return BadRequest();
            }

            _context.Entry(historialConsumo).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!_context.HistorialConsumos.Any(e => e.Id == id))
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

        // DELETE: api/HistorialConsumo/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteHistorialConsumo(int id)
        {
            var historialConsumo = await _context.HistorialConsumos.FindAsync(id);
            if (historialConsumo == null)
            {
                return NotFound();
            }

            _context.HistorialConsumos.Remove(historialConsumo);
            await _context.SaveChangesAsync();

            return NoContent();
        }
    }
}

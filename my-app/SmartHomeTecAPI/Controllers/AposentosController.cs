using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using SmartHomeTecAPI.Models;

namespace SmartHomeTecAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class AposentosController : ControllerBase
    {
        private readonly AppDbContext _context;

        public AposentosController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/Aposentos
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Aposento>>> GetAposentos()
        {
            return await _context.Aposentos.Include(a => a.Cliente).ToListAsync();
        }

        // GET: api/Aposentos/5
        [HttpGet("{id}")]
        public async Task<ActionResult<Aposento>> GetAposento(int id)
        {
            var aposento = await _context.Aposentos.Include(a => a.Cliente).FirstOrDefaultAsync(a => a.Id == id);

            if (aposento == null)
            {
                return NotFound();
            }

            return aposento;
        }

        // POST: api/Aposentos
        [HttpPost]
        public async Task<ActionResult<Aposento>> PostAposento(Aposento aposento)
        {
            _context.Aposentos.Add(aposento);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetAposento), new { id = aposento.Id }, aposento);
        }

        // PUT: api/Aposentos/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutAposento(int id, Aposento aposento)
        {
            if (id != aposento.Id)
            {
                return BadRequest();
            }

            _context.Entry(aposento).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!_context.Aposentos.Any(e => e.Id == id))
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

        // DELETE: api/Aposentos/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteAposento(int id)
        {
            var aposento = await _context.Aposentos.FindAsync(id);
            if (aposento == null)
            {
                return NotFound();
            }

            _context.Aposentos.Remove(aposento);
            await _context.SaveChangesAsync();

            return NoContent();
        }
    }
}

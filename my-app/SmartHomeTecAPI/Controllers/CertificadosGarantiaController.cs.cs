using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using SmartHomeTecAPI.Models;

namespace SmartHomeTecAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class CertificadosGarantiaController : ControllerBase
    {
        private readonly AppDbContext _context;

        public CertificadosGarantiaController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/CertificadosGarantia
        [HttpGet]
        public async Task<ActionResult<IEnumerable<CertificadoGarantia>>> GetCertificadosGarantia()
        {
            return await _context.CertificadosGarantia.Include(cg => cg.Pedido).ToListAsync();
        }

        // GET: api/CertificadosGarantia/5
        [HttpGet("{id}")]
        public async Task<ActionResult<CertificadoGarantia>> GetCertificadoGarantia(int id)
        {
            var certificadoGarantia = await _context.CertificadosGarantia.Include(cg => cg.Pedido).FirstOrDefaultAsync(cg => cg.Id == id);

            if (certificadoGarantia == null)
            {
                return NotFound();
            }

            return certificadoGarantia;
        }

        // POST: api/CertificadosGarantia
        [HttpPost]
        public async Task<ActionResult<CertificadoGarantia>> PostCertificadoGarantia(CertificadoGarantia certificadoGarantia)
        {
            _context.CertificadosGarantia.Add(certificadoGarantia);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetCertificadoGarantia), new { id = certificadoGarantia.Id }, certificadoGarantia);
        }

        // PUT: api/CertificadosGarantia/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutCertificadoGarantia(int id, CertificadoGarantia certificadoGarantia)
        {
            if (id != certificadoGarantia.Id)
            {
                return BadRequest();
            }

            _context.Entry(certificadoGarantia).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!_context.CertificadosGarantia.Any(e => e.Id == id))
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

        // DELETE: api/CertificadosGarantia/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteCertificadoGarantia(int id)
        {
            var certificadoGarantia = await _context.CertificadosGarantia.FindAsync(id);
            if (certificadoGarantia == null)
            {
                return NotFound();
            }

            _context.CertificadosGarantia.Remove(certificadoGarantia);
            await _context.SaveChangesAsync();

            return NoContent();
        }
    }
}

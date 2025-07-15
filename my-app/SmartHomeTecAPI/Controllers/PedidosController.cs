using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using SmartHomeTecAPI.Models;

namespace SmartHomeTecAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class PedidosController : ControllerBase
    {
        private readonly AppDbContext _context;

        public PedidosController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/Pedidos
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Pedido>>> GetPedidos()
        {
            return await _context.Pedidos
                .Include(p => p.Cliente)
                .Include(p => p.Dispositivo)
                .ToListAsync();
        }

        // GET: api/Pedidos/5
        [HttpGet("{id}")]
        public async Task<ActionResult<PedidoDTO>> GetPedido(int id)
        {
            var pedido = await _context.Pedidos.Include(p => p.Cliente).Include(p => p.Dispositivo).FirstOrDefaultAsync(p => p.Id == id);

            if (pedido == null)
            {
                return NotFound();
            }

            var pedidoDTO = new PedidoDTO
            {
                PedidoId = pedido.Id,  // Alias para PedidoId
                EmailCliente = pedido.Cliente.Email,
                NombreDispositivo = pedido.Dispositivo.Nombre,
                Fecha = pedido.Fecha,
                MontoTotal = pedido.MontoTotal
            };

            return pedidoDTO;
        }


      [HttpPost]
        public async Task<ActionResult<Pedido>> PostPedido(PedidoRequest pedidoRequest)
        {
            // Buscar al cliente usando el Email proporcionado en el DTO
            var cliente = await _context.Clientes.FirstOrDefaultAsync(c => c.Email == pedidoRequest.EmailCliente);
            if (cliente == null)
            {
                return NotFound(new { message = "Cliente no encontrado" });
            }

            // Buscar el dispositivo usando el Nombre proporcionado en el DTO
            var dispositivo = await _context.Dispositivos.FirstOrDefaultAsync(d => d.Nombre == pedidoRequest.NombreDispositivo);
            if (dispositivo == null)
            {
                return NotFound(new { message = "Dispositivo no encontrado" });
            }

            // Crear un nuevo pedido
            var nuevoPedido = new Pedido
            {
                ClienteId = cliente.Id,
                DispositivoId = dispositivo.Id,
                Fecha = DateTime.UtcNow,
                MontoTotal = dispositivo.Precio  // Usar el precio del dispositivo
            };

            // Guardar el pedido en la base de datos
            _context.Pedidos.Add(nuevoPedido);
            await _context.SaveChangesAsync();

            // Retornar el pedido recién creado
            return CreatedAtAction(nameof(GetPedido), new { id = nuevoPedido.Id }, nuevoPedido);
        }
        // PUT: api/Pedidos/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutPedido(int id, Pedido pedido)
        {
            if (id != pedido.Id)
            {
                return BadRequest();
            }

            _context.Entry(pedido).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!_context.Pedidos.Any(e => e.Id == id))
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

        // DELETE: api/Pedidos/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeletePedido(int id)
        {
            var pedido = await _context.Pedidos.FindAsync(id);
            if (pedido == null)
            {
                return NotFound();
            }

            _context.Pedidos.Remove(pedido);
            await _context.SaveChangesAsync();

            return NoContent();
        }
    }
}

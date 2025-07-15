using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SmartHomeTecAPI.Data;
using SmartHomeTecAPI.Models;
using MimeKit;
using MailKit.Net.Smtp;
using iTextSharp.text;
using iTextSharp.text.pdf;
using MailKit.Security;


namespace SmartHomeTecAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class FacturasController : ControllerBase
    {
        private readonly AppDbContext _context;

        public FacturasController(AppDbContext context)
        {
            _context = context;
        }

        // GET: api/Facturas
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Factura>>> GetFacturas()
        {
            return await _context.Facturas.Include(f => f.Pedido).ToListAsync();
        }

        // GET: api/Facturas/5
        [HttpGet("{id}")]
        public async Task<ActionResult<Factura>> GetFactura(int id)
        {
            var factura = await _context.Facturas.Include(f => f.Pedido).FirstOrDefaultAsync(f => f.Id == id);

            if (factura == null)
            {
                return NotFound();
            }

            return factura;
        }

        // POST: api/Facturas
        [HttpPost]
        public async Task<ActionResult<Factura>> PostFactura(Factura factura)
        {
            _context.Facturas.Add(factura);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetFactura), new { id = factura.Id }, factura);
        }
        
        [HttpPost("generarFactura")]
        public async Task<ActionResult<Factura>> GenerarFactura(int pedidoId)
        {
            // Incluir el cliente en la consulta para obtener su correo
            var pedido = await _context.Pedidos.Include(p => p.Dispositivo).Include(p => p.Cliente).FirstOrDefaultAsync(p => p.Id == pedidoId);
            if (pedido == null)
            {
                return NotFound(new { message = "Pedido no encontrado" });
            }

            // Generar número de factura único
            var numeroFactura = await GenerarNumeroFactura();

            // Crear factura utilizando MontoTotal en lugar de Precio
            var factura = new Factura
            {
                PedidoId = pedido.Id,
                NumeroFactura = numeroFactura,
                FechaCompra = DateTime.UtcNow,
                TipoDispositivo = pedido.Dispositivo.Tipo,
                Precio = pedido.MontoTotal  // Usar MontoTotal del pedido
            };

            _context.Facturas.Add(factura);
            await _context.SaveChangesAsync();

            // Enviar el correo con los archivos adjuntos (factura y certificado de garantía) utilizando el email del cliente
            await EnviarCorreoConFacturaYCertificado(pedido.Cliente.Email, factura);

            return CreatedAtAction(nameof(GetFactura), new { id = factura.Id }, factura);
        }


        // Método para generar un número de factura único
        private async Task<string> GenerarNumeroFactura()
        {
            var ultimaFactura = await _context.Facturas.OrderByDescending(f => f.Id).FirstOrDefaultAsync();
            int nuevoNumero = ultimaFactura != null ? int.Parse(ultimaFactura.NumeroFactura) + 1 : 1;
            return nuevoNumero.ToString("D8"); // Número de factura con formato de 8 dígitos
        }

        // Método para generar el PDF de la factura
        private async Task<string> GenerarPDFFactura(Factura factura)
        {
            string rutaArchivo = $"factura_{factura.NumeroFactura}.pdf";

            using (var fileStream = new FileStream(rutaArchivo, FileMode.Create))
            {
                Document doc = new Document();
                PdfWriter.GetInstance(doc, fileStream);
                doc.Open();
                doc.Add(new Paragraph($"Factura Número: {factura.NumeroFactura}"));
                doc.Add(new Paragraph($"Fecha de Compra: {factura.FechaCompra}"));
                doc.Add(new Paragraph($"Tipo de Dispositivo: {factura.TipoDispositivo}"));
                doc.Add(new Paragraph($"Precio: {factura.Precio}"));
                doc.Close();
            }

            return rutaArchivo;
        }

        // Método para generar el PDF del certificado de garantía
        private async Task<string> GenerarPDFCertificadoGarantia(int pedidoId)
        {
            var pedido = await _context.Pedidos.Include(p => p.Dispositivo).FirstOrDefaultAsync(p => p.Id == pedidoId);
            if (pedido == null || pedido.Dispositivo == null)
            {
                throw new Exception("Pedido o dispositivo no encontrado.");
            }

            string garantiaDispositivo = pedido.Dispositivo.Garantia ?? "Garantía no especificada";  // Utiliza la garantía del dispositivo

            string rutaCertificado = $"certificado_garantia_{pedidoId}.pdf";

            using (var fileStream = new FileStream(rutaCertificado, FileMode.Create))
            {
                Document doc = new Document();
                PdfWriter.GetInstance(doc, fileStream);
                doc.Open();
                doc.Add(new Paragraph($"Certificado de Garantía"));
                doc.Add(new Paragraph($"Número de Pedido: {pedidoId}"));
                doc.Add(new Paragraph($"Garantía del Dispositivo: {garantiaDispositivo}"));  // Incluye la garantía del dispositivo en el PDF
                doc.Close();
            }

            return rutaCertificado;
        }

        // Método privado para enviar el correo con la factura y el certificado adjuntos
        private async Task EnviarCorreoConFacturaYCertificado(string email, Factura factura)
        {
            // Configura la información del correo
            var message = new MimeMessage();
            message.From.Add(new MailboxAddress("SmartHomeTec", "yitanr@gmail.com"));
            message.To.Add(new MailboxAddress("", email));
            message.Subject = "Factura y Certificado de Garantía";

            // Cuerpo del correo
            var builder = new BodyBuilder
            {
                TextBody = "Adjunto encontrará la factura de su compra y el certificado de garantía."
            };

            // Adjunta los archivos PDF generados (factura y certificado)
            builder.Attachments.Add(await GenerarPDFFactura(factura));
            builder.Attachments.Add(await GenerarPDFCertificadoGarantia(factura.PedidoId));

            message.Body = builder.ToMessageBody();

            // Configura el cliente SMTP con Gmail
            using (var client = new SmtpClient())
            {
                await client.ConnectAsync("smtp.gmail.com", 587, SecureSocketOptions.StartTls);
                await client.AuthenticateAsync("yitanr@gmail.com", "gtsk jhyg ooal tiox"); // Aquí va la contraseña de aplicación generada
                await client.SendAsync(message);
                await client.DisconnectAsync(true);
            }
        }

        // PUT: api/Facturas/5
        [HttpPut("{id}")]
        public async Task<IActionResult> PutFactura(int id, Factura factura)
        {
            if (id != factura.Id)
            {
                return BadRequest();
            }

            _context.Entry(factura).State = EntityState.Modified;

            try
            {
                await _context.SaveChangesAsync();
            }
            catch (DbUpdateConcurrencyException)
            {
                if (!_context.Facturas.Any(e => e.Id == id))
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

        // DELETE: api/Facturas/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteFactura(int id)
        {
            var factura = await _context.Facturas.FindAsync(id);
            if (factura == null)
            {
                return NotFound();
            }

            _context.Facturas.Remove(factura);
            await _context.SaveChangesAsync();

            return NoContent();
        }
    }
}

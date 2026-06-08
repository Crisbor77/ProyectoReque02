using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize]
    public class PagosController : ControllerBase
    {
        private readonly PagoRepository _repository;

        public PagosController(PagoRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("realizar")]
        public IActionResult RealizarPago([FromBody] PagoDTO pago)
        {
            try
            {
                var comprobante = _repository.RegistrarPago(pago);
                return Ok(new
                {
                    Mensaje = "Pago realizado correctamente",
                    Comprobante = comprobante
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpGet("historial/{usuarioConductorId}")]
        public IActionResult ObtenerHistorial(int usuarioConductorId)
        {
            try
            {
                var pagos = _repository.ObtenerHistorialPagos(usuarioConductorId);
                return Ok(pagos);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}

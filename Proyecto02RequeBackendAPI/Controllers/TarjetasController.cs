using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize]
    public class TarjetasController : ControllerBase
    {
        private readonly TarjetaRepository _repository;

        public TarjetasController(TarjetaRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("registrar")]
        public IActionResult RegistrarTarjeta([FromBody] TarjetaDTO nuevaTarjeta)
        {
            try
            {
                bool registrado = _repository.Registrar(nuevaTarjeta);
                if (!registrado) return BadRequest(new { Mensaje = "No se pudo registrar la tarjeta" });
                
                return Ok(new { Mensaje = "Tarjeta registrada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpGet("usuario/{usuarioConductorId}")]
        public IActionResult ObtenerTarjetas(int usuarioConductorId)
        {
            try
            {
                var tarjetas = _repository.ObtenerPorUsuario(usuarioConductorId);
                return Ok(tarjetas);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpDelete("eliminar/{tarjetaId}")]
        public IActionResult EliminarTarjeta(int tarjetaId)
        {
            try
            {
                bool eliminado = _repository.Eliminar(tarjetaId);
                if (!eliminado) return BadRequest(new { Mensaje = "No se pudo eliminar la tarjeta" });
                
                return Ok(new { Mensaje = "Tarjeta eliminada" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}
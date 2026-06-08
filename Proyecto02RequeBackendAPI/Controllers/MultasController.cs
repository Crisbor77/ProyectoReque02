using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize]
    public class MultasController : ControllerBase
    {
        private readonly MultaRepository _repository;

        public MultasController(MultaRepository repository)
        {
            _repository = repository;
        }

        [HttpGet("usuario/{usuarioConductorId}")]
        public IActionResult ObtenerMultas(int usuarioConductorId)
        {
            try
            {
                var multas = _repository.ObtenerMultasPorUsuario(usuarioConductorId);
                return Ok(multas);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPost("registrar")]
        public IActionResult Registrar([FromBody] MultaDTO nueva)
        {
            try
            {
                _repository.RegistrarMulta(nueva);
                return Ok(new { Mensaje = "Multa registrada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("pagar/{multaId}")]
        public IActionResult MarcarPagada(int multaId)
        {
            try
            {
                _repository.MarcarMultaPagada(multaId);
                return Ok(new { Mensaje = "Multa marcada como pagada" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize]
    public class SesionesController : ControllerBase
    {
        private readonly SesionRepository _repository;

        public SesionesController(SesionRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("iniciar")]
        public IActionResult Iniciar([FromBody] SesionDTO nueva)
        {
            try
            {
                _repository.IniciarSesion(nueva);
                return Ok(new { Mensaje = "Sesión iniciada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpGet("activa/{usuarioConductorId}")]
        public IActionResult ObtenerActiva(int usuarioConductorId)
        {
            try
            {
                var sesion = _repository.ObtenerSesionActiva(usuarioConductorId);

                if (sesion == null)
                    return NotFound(new { Mensaje = "No hay sesión activa" });

                return Ok(sesion);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("finalizar/{sesionId}")]
        public IActionResult Finalizar(int sesionId)
        {
            try
            {
                _repository.FinalizarSesion(sesionId);
                return Ok(new { Mensaje = "Sesión finalizada correctamente" });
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
                // Retorna formato enriquecido con zona, tiempo y espacio — compatible con frontend Android
                var historial = _repository.ObtenerHistorialFormateado(usuarioConductorId);
                return Ok(historial);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}
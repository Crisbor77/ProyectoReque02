using Microsoft.AspNetCore.Mvc;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class ZonasController : ControllerBase
    {
        private readonly ZonaRepository _repository;

        public ZonasController(ZonaRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("registrar")]
        public IActionResult Registrar([FromBody] ZonaDTO nueva)
        {
            try
            {
                _repository.RegistrarZona(nueva);
                return Ok(new { Mensaje = "Zona registrada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpGet("municipalidad/{administradorId}")]
        public IActionResult ObtenerZonas(int administradorId)
        {
            try
            {
                var zonas = _repository.ObtenerZonasPorMunicipalidad(administradorId);
                return Ok(zonas);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("tarifa/{zonaId}")]
        public IActionResult ActualizarTarifa(int zonaId, [FromBody] decimal nuevaTarifa)
        {
            try
            {
                _repository.ActualizarTarifa(zonaId, nuevaTarifa);
                return Ok(new { Mensaje = "Tarifa actualizada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("editar/{zonaId}")]
        public IActionResult EditarZona(int zonaId, [FromBody] ZonaDTO datosActualizados)
        {
            try
            {
                bool actualizado = _repository.ActualizarZona(zonaId, datosActualizados);
                if (!actualizado) return BadRequest(new { Mensaje = "No se pudo actualizar la zona" });
                return Ok(new { Mensaje = "Zona actualizada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("desactivar/{zonaId}")]
        public IActionResult Desactivar(int zonaId)
        {
            try
            {
                _repository.DesactivarZona(zonaId);
                return Ok(new { Mensaje = "Zona desactivada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}
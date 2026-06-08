using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize] // Lectura: cualquier usuario autenticado. Escritura: solo Administrador (ver cada endpoint)
    public class ZonasController : ControllerBase
    {
        private readonly ZonaRepository _repository;

        public ZonasController(ZonaRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("registrar")]
        [Authorize(Roles = "Administrador")] // REQ-7: solo el administrador gestiona zonas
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

        // GET /api/zonas/cercanas?lat=9.9281&lng=-84.0907&radio=5
        [HttpGet("cercanas")]
        public IActionResult ObtenerZonasCercanas([FromQuery] double lat, [FromQuery] double lng, [FromQuery] double radio = 5)
        {
            try
            {
                var zonas = _repository.ObtenerZonasCercanas(lat, lng, radio);
                return Ok(zonas);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("tarifa/{zonaId}")]
        [Authorize(Roles = "Administrador")]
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
        [Authorize(Roles = "Administrador")]
        public IActionResult EditarZona(int zonaId, [FromBody] ZonaDTO datosActualizados)
        {
            try
            {
                bool actualizado = _repository.ActualizarZona(zonaId, datosActualizados);
                if (!actualizado)
                    return BadRequest(new { Mensaje = "No se pudo actualizar la zona" });

                return Ok(new { Mensaje = "Zona actualizada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("desactivar/{zonaId}")]
        [Authorize(Roles = "Administrador")]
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

        [HttpPut("activar/{zonaId}")]
        [Authorize(Roles = "Administrador")]
        public IActionResult Activar(int zonaId)
        {
            try
            {
                _repository.ActivarZona(zonaId);
                return Ok(new { Mensaje = "Zona activada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpGet("historial-tarifa/{zonaId}")]
        [Authorize(Roles = "Administrador")]
        public IActionResult GetHistorialTarifa(int zonaId)
        {
            try
            {
                var historial = _repository.GetHistorialTarifa(zonaId);
                return Ok(historial);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}

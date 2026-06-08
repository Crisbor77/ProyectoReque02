using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize(Roles = "Administrador")] // CU-12: reportes solo para administradores municipales
    public class ReportesController : ControllerBase
    {
        private readonly ReporteRepository _repository;

        public ReportesController(ReporteRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("resumen")]
        public IActionResult ObtenerResumen([FromBody] ReporteFiltroDTO filtro)
        {
            try
            {
                var reporte = _repository.ObtenerResumen(
                    filtro.AdministradorId,
                    filtro.FechaInicio,
                    filtro.FechaFin
                );
                return Ok(reporte);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPost("zonas")]
        public IActionResult ObtenerPorZonas([FromBody] ReporteFiltroDTO filtro)
        {
            try
            {
                var reporte = _repository.ObtenerIngresosPorZona(
                    filtro.AdministradorId,
                    filtro.FechaInicio,
                    filtro.FechaFin
                );
                return Ok(reporte);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}
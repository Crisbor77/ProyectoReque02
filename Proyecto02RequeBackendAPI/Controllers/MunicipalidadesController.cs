using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize]
    public class MunicipalidadesController : ControllerBase
    {
        private readonly MunicipalidadRepository _repository;

        public MunicipalidadesController(MunicipalidadRepository repository)
        {
            _repository = repository;
        }

        // El frontend llama a api/Zonas/municipalidades — se agrega ruta adicional para compatibilidad
        [HttpGet]
        [Route("~/api/Zonas/municipalidades")]
        public IActionResult ObtenerTodas()
        {
            try
            {
                var municipalidades = _repository.ObtenerTodas();
                return Ok(municipalidades);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}

using Microsoft.AspNetCore.Mvc;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class VehiculosController : ControllerBase
    {
        private readonly VehiculoRepository _repository;

        public VehiculosController(VehiculoRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("registrar")]
        public IActionResult Registrar([FromBody] VehiculoDTO nuevo)
        {
            try
            {
                _repository.RegistrarVehiculo(
                    nuevo.NumeroPlaca,
                    nuevo.MarcaVehiculo,
                    nuevo.ModeloVehiculo,
                    nuevo.UsuarioConductorId
                );

                return Ok(new
                {
                    Mensaje = "Vehiculo registrado correctamente"
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    Error = ex.Message
                });
            }
        }


        [HttpGet("usuario/{id}")]
        public IActionResult ObtenerVehiculos(int id)
        {
            try
            {
                var vehiculos = _repository.ObtenerVehiculosPorUsuario(id);

                return Ok(vehiculos);
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    Error = ex.Message
                });
            }
        }

        [HttpDelete("eliminar/{numeroPlaca}")]
        public IActionResult Eliminar(string numeroPlaca)
        {
            try
            {
                bool eliminado = _repository.EliminarVehiculo(numeroPlaca);
                if (!eliminado)
                {
                    return BadRequest(new { Mensaje = "No se pudo eliminar el vehículo. Puede que no exista." });
                }
                return Ok(new { Mensaje = "Vehículo eliminado correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}
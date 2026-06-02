using Microsoft.AspNetCore.Mvc;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class ConductoresController : ControllerBase
    {
        private readonly ConductorRepository _repository;

        public ConductoresController(ConductorRepository repository)
        {
            _repository = repository;
        }

        [HttpPost("registrar")]
        public IActionResult Registrar([FromBody] ConductorDTO nuevo)
        {
            try
            {
                _repository.RegistrarConductor(nuevo.Nombre,nuevo.Apellido1,nuevo.Apellido2,nuevo.Cedula,nuevo.Correo,nuevo.Contrasena);
                return Ok(new { Mensaje = "Registrado correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPost("login")]
        public IActionResult Login([FromBody] ConductorLoginDTO login)
        {
            try
            {
                var usuario =
                    _repository.Login(login.Correo, login.Contrasena);

                if (usuario == null)
                {
                    return Unauthorized(new
                    {
                        Mensaje = "Correo o contraseña incorrectos"
                    });
                }

                return Ok(usuario);
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    Error = ex.Message
                });
            }
        }
    }
}
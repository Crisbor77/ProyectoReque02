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

        [HttpGet("perfil/{id}")]
        public IActionResult ObtenerPerfil(int id)
        {
            try
            {
                var perfil = _repository.ObtenerPorId(id);
                if (perfil == null)
                {
                    return NotFound(new { Mensaje = "Conductor no encontrado" });
                }
                return Ok(perfil);
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("perfil/{id}")]
        public IActionResult ActualizarPerfil(int id, [FromBody] ConductorDTO datos)
        {
            try
            {
                bool actualizado = _repository.ActualizarPerfil(id, datos);
                if (!actualizado)
                {
                    return BadRequest(new { Mensaje = "Error al actualizar perfil o usuario no encontrado" });
                }
                return Ok(new { Mensaje = "Perfil actualizado exitosamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using Proyecto02RequeBackendAPI.Models.DTOs;
using Proyecto02RequeBackendAPI.Data.Repositorios;
using Proyecto02RequeBackendAPI.Services;

namespace Proyecto02RequeBackendAPI.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize] // Requiere token JWT válido por defecto en todos los endpoints
    public class ConductoresController : ControllerBase
    {
        private readonly ConductorRepository _repository;
        private readonly JwtService _jwtService;

        public ConductoresController(ConductorRepository repository, JwtService jwtService)
        {
            _repository = repository;
            _jwtService = jwtService;
        }

        [HttpPost("registrar")]
        [AllowAnonymous] // Auto-registro de conductores (REQ-6)
        public IActionResult Registrar([FromBody] ConductorDTO nuevo)
        {
            try
            {
                _repository.RegistrarConductor(nuevo.Nombre, nuevo.Apellido1, nuevo.Apellido2, nuevo.Cedula, nuevo.Correo, nuevo.Contrasena);
                return Ok(new { Mensaje = "Registrado correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPost("login")]
        [AllowAnonymous] // Autenticación: punto de entrada sin token
        public IActionResult Login([FromBody] ConductorLoginDTO login)
        {
            try
            {
                var usuario = _repository.Login(login.Correo, login.Contrasena);

                if (usuario == null)
                    return Unauthorized(new { Mensaje = "Correo o contraseña incorrectos" });

                // Extraer datos del objeto anónimo para generar el token
                dynamic u = usuario;
                int usuarioId = (int)u.UsuarioConductorId;
                string rol = (string)u.Rol;
                string token = _jwtService.GenerarToken(usuarioId, rol);

                // Nombres en camelCase para que coincidan con los @SerializedName del frontend Android
                return Ok(new
                {
                    id = (int)u.UsuarioConductorId,
                    nombreCompleto = (string)u.NombreCompleto,
                    correoElectronico = (string)u.CorreoElectronico,
                    cedula = (string)u.Cedula,
                    rol = (string)u.Rol,
                    token = token
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpGet("perfil/{id}")]
        public IActionResult ObtenerPerfil(int id)
        {
            try
            {
                var perfil = _repository.ObtenerPorId(id);
                if (perfil == null)
                    return NotFound(new { Mensaje = "Conductor no encontrado" });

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
                    return BadRequest(new { Mensaje = "Error al actualizar perfil o usuario no encontrado" });

                return Ok(new { Mensaje = "Perfil actualizado exitosamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPut("cambiar-contrasena/{id}")]
        public IActionResult CambiarContrasena(int id, [FromBody] CambioContrasenaDTO datos)
        {
            try
            {
                bool cambiado = _repository.CambiarContrasena(id, datos.ContrasenaActual, datos.NuevaContrasena);
                if (!cambiado)
                    return BadRequest(new { Mensaje = "La contraseña actual es incorrecta" });

                return Ok(new { Mensaje = "Contraseña actualizada correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }

        [HttpPost("registrar-token-fcm")]
        public IActionResult RegistrarTokenFcm([FromBody] TokenFcmDTO datos)
        {
            try
            {
                _repository.GuardarTokenFcm(datos.UsuarioConductorId, datos.Token);
                return Ok(new { Mensaje = "Token FCM registrado correctamente" });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Error = ex.Message });
            }
        }
    }
}

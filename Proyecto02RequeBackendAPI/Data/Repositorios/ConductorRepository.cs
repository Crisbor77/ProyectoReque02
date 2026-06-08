using Microsoft.Data.SqlClient;
using System.Data;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class ConductorRepository
    {
        private readonly ConexionAzure _conexion;

        public ConductorRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public void RegistrarConductor(
            string nombre,
            string apellido1,
            string apellido2,
            string cedula,
            string correo,
            string contrasena)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spRegistrarNuevoUsuarioConductor", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inNombre", nombre);
                cmd.Parameters.AddWithValue("@inApellido1", apellido1);
                cmd.Parameters.AddWithValue("@inApellido2", apellido2);
                cmd.Parameters.AddWithValue("@inCedula", cedula);
                cmd.Parameters.AddWithValue("@inCorreo", correo);
                cmd.Parameters.AddWithValue("@inContrasena", contrasena);

                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public object? Login(string correo, string contrasena)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spLoginConductor", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inCorreo", correo);
                cmd.Parameters.AddWithValue("@inContrasena", contrasena);

                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    if (reader.Read())
                    {
                        return new
                        {
                            UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"]),
                            NombreCompleto = reader["NombreCompleto"].ToString(),
                            CorreoElectronico = reader["CorreoElectronico"].ToString(),
                            Cedula = reader["Cedula"].ToString(),
                            Rol = reader["Rol"].ToString()
                        };
                    }
                }
            }

            return null;
        }

        public ConductorDTO? ObtenerPorId(int id)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "SELECT Nombre, Apellido1, Apellido2, Cedula, CorreoElectronico AS Correo FROM UsuariosConductores WHERE UsuarioConductorId = @Id",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Id", id);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    if (reader.Read())
                    {
                        return new ConductorDTO
                        {
                            Nombre = reader["Nombre"].ToString()!,
                            Apellido1 = reader["Apellido1"].ToString()!,
                            Apellido2 = reader["Apellido2"].ToString()!,
                            Cedula = reader["Cedula"].ToString()!,
                            Correo = reader["Correo"].ToString()!,
                            Contrasena = ""
                        };
                    }
                }
            }

            return null;
        }

        public bool ActualizarPerfil(int id, ConductorDTO datos)
        {
            // Si el frontend envía una contraseña nueva (no nula ni vacía), también se actualiza.
            // El frontend envía null cuando el usuario no modificó la contraseña ("********").
            bool actualizaContrasena = !string.IsNullOrWhiteSpace(datos.Contrasena);

            string query = actualizaContrasena
                ? "UPDATE UsuariosConductores SET Nombre = @Nombre, Apellido1 = @Apellido1, Apellido2 = @Apellido2, CorreoElectronico = @Correo, Contrasena = @Contrasena WHERE UsuarioConductorId = @Id"
                : "UPDATE UsuariosConductores SET Nombre = @Nombre, Apellido1 = @Apellido1, Apellido2 = @Apellido2, CorreoElectronico = @Correo WHERE UsuarioConductorId = @Id";

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(query, conexion))
            {
                cmd.Parameters.AddWithValue("@Id", id);
                cmd.Parameters.AddWithValue("@Nombre", datos.Nombre);
                cmd.Parameters.AddWithValue("@Apellido1", datos.Apellido1);
                cmd.Parameters.AddWithValue("@Apellido2", datos.Apellido2);
                cmd.Parameters.AddWithValue("@Correo", datos.Correo);
                if (actualizaContrasena)
                    cmd.Parameters.AddWithValue("@Contrasena", datos.Contrasena);

                conexion.Open();
                return cmd.ExecuteNonQuery() > 0;
            }
        }

        public bool CambiarContrasena(int id, string contrasenaActual, string nuevaContrasena)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                // Verificar que la contraseña actual sea correcta
                string queryVerificar = "SELECT COUNT(*) FROM UsuariosConductores WHERE UsuarioConductorId = @Id AND Contrasena = @ContrasenaActual";
                using (var cmdVerificar = new SqlCommand(queryVerificar, conexion))
                {
                    cmdVerificar.Parameters.AddWithValue("@Id", id);
                    cmdVerificar.Parameters.AddWithValue("@ContrasenaActual", contrasenaActual);

                    conexion.Open();
                    int coincidencias = Convert.ToInt32(cmdVerificar.ExecuteScalar());

                    if (coincidencias == 0)
                        return false;
                }

                // Actualizar la contraseña
                string queryActualizar = "UPDATE UsuariosConductores SET Contrasena = @NuevaContrasena WHERE UsuarioConductorId = @Id";
                using (var cmdActualizar = new SqlCommand(queryActualizar, conexion))
                {
                    cmdActualizar.Parameters.AddWithValue("@Id", id);
                    cmdActualizar.Parameters.AddWithValue("@NuevaContrasena", nuevaContrasena);
                    return cmdActualizar.ExecuteNonQuery() > 0;
                }
            }
        }

        public void GuardarTokenFcm(int usuarioConductorId, string token)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                // Inserta o actualiza el token FCM del usuario
                string query = @"
                    IF EXISTS (SELECT 1 FROM TokensFcm WHERE UsuarioConductorId = @Id)
                        UPDATE TokensFcm SET Token = @Token, FechaRegistro = GETDATE() WHERE UsuarioConductorId = @Id
                    ELSE
                        INSERT INTO TokensFcm (UsuarioConductorId, Token) VALUES (@Id, @Token)";

                using (var cmd = new SqlCommand(query, conexion))
                {
                    cmd.Parameters.AddWithValue("@Id", usuarioConductorId);
                    cmd.Parameters.AddWithValue("@Token", token);
                    conexion.Open();
                    cmd.ExecuteNonQuery();
                }
            }
        }

        public string? ObtenerTokenFcm(int usuarioConductorId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "SELECT Token FROM TokensFcm WHERE UsuarioConductorId = @Id",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Id", usuarioConductorId);
                conexion.Open();
                var resultado = cmd.ExecuteScalar();
                return resultado?.ToString();
            }
        }
    }
}

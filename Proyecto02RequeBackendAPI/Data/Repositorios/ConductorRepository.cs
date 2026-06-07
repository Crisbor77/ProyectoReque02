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
            {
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
        }

        public object? Login(string correo, string contrasena)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                using (var cmd = new SqlCommand("dbo.spLoginConductor", conexion))
                {
                    cmd.CommandType = CommandType.StoredProcedure;

                    Console.WriteLine($"Correo: {correo}, Contrasena: {contrasena}");
                    cmd.Parameters.AddWithValue("@inCorreo", correo);
                    cmd.Parameters.AddWithValue("@inContrasena", contrasena);

                    conexion.Open();

                    using (var reader = cmd.ExecuteReader())
                    {
                        if (reader.Read())
                        {
                            return new
                            {
                                UsuarioConductorId =
        Convert.ToInt32(reader["UsuarioConductorId"]),

                                NombreCompleto =
        reader["NombreCompleto"].ToString(),

                                CorreoElectronico =
        reader["CorreoElectronico"].ToString(),

                                Cedula = 
        reader["Cedula"].ToString(),

                                Rol =
        reader["Rol"].ToString()
                            };
                        }
                    }
                }
            }

            return null;
        }

        public ConductorDTO ObtenerPorId(int id)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                using (var cmd = new SqlCommand("SELECT Nombre, Apellido1, Apellido2, Cedula, CorreoElectronico AS Correo FROM UsuariosConductores WHERE UsuarioConductorId = @Id", conexion))
                {
                    cmd.Parameters.AddWithValue("@Id", id);
                    conexion.Open();
                    using (var reader = cmd.ExecuteReader())
                    {
                        if (reader.Read())
                        {
                            return new ConductorDTO
                            {
                                Nombre = reader["Nombre"].ToString(),
                                Apellido1 = reader["Apellido1"].ToString(),
                                Apellido2 = reader["Apellido2"].ToString(),
                                Cedula = reader["Cedula"].ToString(),
                                Correo = reader["Correo"].ToString(),
                                Contrasena = "" // No devolver la contraseña
                            };
                        }
                    }
                }
            }
            return null;
        }

        public bool ActualizarPerfil(int id, ConductorDTO datos)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                using (var cmd = new SqlCommand("UPDATE UsuariosConductores SET Nombre = @Nombre, Apellido1 = @Apellido1, Apellido2 = @Apellido2, CorreoElectronico = @Correo WHERE UsuarioConductorId = @Id", conexion))
                {
                    cmd.Parameters.AddWithValue("@Id", id);
                    cmd.Parameters.AddWithValue("@Nombre", datos.Nombre);
                    cmd.Parameters.AddWithValue("@Apellido1", datos.Apellido1);
                    cmd.Parameters.AddWithValue("@Apellido2", datos.Apellido2);
                    cmd.Parameters.AddWithValue("@Correo", datos.Correo);
                    // Asumiremos que la cédula no se actualiza (o si sí, puedes agregarla aquí)

                    conexion.Open();
                    int filasAfectadas = cmd.ExecuteNonQuery();
                    return filasAfectadas > 0;
                }
            }
        }
    }
}
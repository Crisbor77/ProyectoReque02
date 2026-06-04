using Microsoft.Data.SqlClient;
using System.Data;
using Proyecto02RequeBackendAPI.Data.Conexiones;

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
    }
}
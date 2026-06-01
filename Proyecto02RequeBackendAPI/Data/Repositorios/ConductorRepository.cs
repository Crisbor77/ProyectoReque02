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

        public void RegistrarConductor(string nombre, string correo, string contrasena)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                using (var cmd = new SqlCommand("dbo.spRegistrarNuevoUsuarioConductor", conexion))
                {
                    cmd.CommandType = CommandType.StoredProcedure;
                    cmd.Parameters.AddWithValue("@inNombreCompleto", nombre);
                    cmd.Parameters.AddWithValue("@inCorreo", correo);
                    cmd.Parameters.AddWithValue("@inContrasena", contrasena);

                    conexion.Open();
                    cmd.ExecuteNonQuery();
                }
            }
        }
    }
}
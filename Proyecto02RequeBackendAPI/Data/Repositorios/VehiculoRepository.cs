using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;
using System.Data;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class VehiculoRepository
    {
        private readonly ConexionAzure _conexion;

        public VehiculoRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public void RegistrarVehiculo(
            string numeroPlaca,
            string marcaVehiculo,
            string modeloVehiculo,
            int usuarioConductorId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                using (var cmd = new SqlCommand("dbo.spRegistrarVehiculo", conexion))
                {
                    cmd.CommandType = CommandType.StoredProcedure;

                    cmd.Parameters.AddWithValue("@inNumeroPlaca", numeroPlaca);
                    cmd.Parameters.AddWithValue("@inMarcaVehiculo", marcaVehiculo);
                    cmd.Parameters.AddWithValue("@inModeloVehiculo", modeloVehiculo);
                    cmd.Parameters.AddWithValue("@inUsuarioConductorId", usuarioConductorId);

                    conexion.Open();
                    cmd.ExecuteNonQuery();
                }
            }
        }


        public List<VehiculoDTO> ObtenerVehiculosPorUsuario(int usuarioConductorId)
        {
            var lista = new List<VehiculoDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            {
                string query = @"
            SELECT
                NumeroPlaca,
                MarcaVehiculo,
                ModeloVehiculo,
                UsuarioConductorId
            FROM VehiculosRegistrados
            WHERE UsuarioConductorId = @usuarioId";

                using (var cmd = new SqlCommand(query, conexion))
                {
                    cmd.Parameters.AddWithValue("@usuarioId", usuarioConductorId);

                    conexion.Open();

                    using (var reader = cmd.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            lista.Add(new VehiculoDTO
                            {
                                NumeroPlaca = reader["NumeroPlaca"].ToString(),
                                MarcaVehiculo = reader["MarcaVehiculo"].ToString(),
                                ModeloVehiculo = reader["ModeloVehiculo"].ToString(),
                                UsuarioConductorId =
                                    Convert.ToInt32(reader["UsuarioConductorId"])
                            });
                        }
                    }
                }
            }

            return lista;
        }

        public bool EliminarVehiculo(string numeroPlaca)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                // Asumiendo que la tabla se llama VehiculosRegistrados o Vehiculos. Ajusta si tienes otro nombre.
                string query = "DELETE FROM VehiculosRegistrados WHERE NumeroPlaca = @NumeroPlaca";
                using (var cmd = new SqlCommand(query, conexion))
                {
                    cmd.Parameters.AddWithValue("@NumeroPlaca", numeroPlaca);
                    conexion.Open();
                    int filasAfectadas = cmd.ExecuteNonQuery();
                    return filasAfectadas > 0;
                }
            }
        }
    }
}
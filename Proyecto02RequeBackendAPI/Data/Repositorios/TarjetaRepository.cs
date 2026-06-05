using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class TarjetaRepository
    {
        private readonly ConexionAzure _conexion;

        public TarjetaRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public bool Registrar(TarjetaDTO tarjeta)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                // Asumiendo el nombre de la tabla "Tarjetas", ajusta si se llama distinto
                string query = "INSERT INTO Tarjetas (UsuarioConductorId, Numero, FechaVencimiento, Cvc) VALUES (@UsuarioConductorId, @Numero, @FechaVencimiento, @Cvc)";
                using (var cmd = new SqlCommand(query, conexion))
                {
                    cmd.Parameters.AddWithValue("@UsuarioConductorId", tarjeta.UsuarioConductorId);
                    cmd.Parameters.AddWithValue("@Numero", tarjeta.Numero);
                    cmd.Parameters.AddWithValue("@FechaVencimiento", tarjeta.FechaVencimiento);
                    cmd.Parameters.AddWithValue("@Cvc", tarjeta.Cvc);

                    conexion.Open();
                    int filas = cmd.ExecuteNonQuery();
                    return filas > 0;
                }
            }
        }

        public List<TarjetaDTO> ObtenerPorUsuario(int usuarioConductorId)
        {
            var lista = new List<TarjetaDTO>();
            using (var conexion = _conexion.ObtenerConexion())
            {
                string query = "SELECT Id, UsuarioConductorId, Numero, FechaVencimiento, Cvc FROM Tarjetas WHERE UsuarioConductorId = @Id";
                using (var cmd = new SqlCommand(query, conexion))
                {
                    cmd.Parameters.AddWithValue("@Id", usuarioConductorId);
                    conexion.Open();
                    using (var reader = cmd.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            lista.Add(new TarjetaDTO
                            {
                                Id = Convert.ToInt32(reader["Id"]),
                                UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"]),
                                Numero = reader["Numero"].ToString(),
                                FechaVencimiento = reader["FechaVencimiento"].ToString(),
                                Cvc = reader["Cvc"].ToString()
                            });
                        }
                    }
                }
            }
            return lista;
        }

        public bool Eliminar(int tarjetaId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                string query = "DELETE FROM Tarjetas WHERE Id = @Id";
                using (var cmd = new SqlCommand(query, conexion))
                {
                    cmd.Parameters.AddWithValue("@Id", tarjetaId);
                    conexion.Open();
                    int filas = cmd.ExecuteNonQuery();
                    return filas > 0;
                }
            }
        }
    }
}
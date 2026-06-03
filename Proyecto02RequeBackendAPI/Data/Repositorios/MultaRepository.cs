using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;
using System.Data;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class MultaRepository
    {
        private readonly ConexionAzure _conexion;

        public MultaRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public List<MultaDTO> ObtenerMultasPorUsuario(int usuarioConductorId)
        {
            var lista = new List<MultaDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spObtenerMultasPorUsuario", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inUsuarioConductorId", usuarioConductorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new MultaDTO
                        {
                            MultaId = Convert.ToInt32(reader["MultaId"]),
                            NumeroEspacio = Convert.ToInt32(reader["NumeroEspacio"]),
                            NumeroPlaca = reader["NumeroPlaca"].ToString(),
                            UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"]),
                            FechaHora = Convert.ToDateTime(reader["FechaHora"]),
                            Monto = Convert.ToDecimal(reader["Monto"]),
                            Estado = reader["Estado"].ToString()
                        });
                    }
                }
            }

            return lista;
        }

        public void RegistrarMulta(MultaDTO multa)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spRegistrarMulta", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inNumeroEspacio", multa.NumeroEspacio);
                cmd.Parameters.AddWithValue("@inNumeroPlaca", multa.NumeroPlaca);
                cmd.Parameters.AddWithValue("@inUsuarioConductorId", multa.UsuarioConductorId);
                cmd.Parameters.AddWithValue("@inMonto", multa.Monto);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public void MarcarMultaPagada(int multaId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spMarcarMultaPagada", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inMultaId", multaId);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }
    }
}
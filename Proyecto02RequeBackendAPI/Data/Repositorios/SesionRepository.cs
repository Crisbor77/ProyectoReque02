using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;
using System.Data;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class SesionRepository
    {
        private readonly ConexionAzure _conexion;

        public SesionRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public void IniciarSesion(SesionDTO sesion)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spIniciarSesion", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inNumeroEspacio", sesion.NumeroEspacio);
                cmd.Parameters.AddWithValue("@inNumeroPlaca", sesion.NumeroPlaca);
                cmd.Parameters.AddWithValue("@inUsuarioConductorId", sesion.UsuarioConductorId);
                cmd.Parameters.AddWithValue("@inZonaId", sesion.ZonaId);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public SesionDTO? ObtenerSesionActiva(int usuarioConductorId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spObtenerSesionActiva", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inUsuarioConductorId", usuarioConductorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    if (reader.Read())
                    {
                        return new SesionDTO
                        {
                            SesionId = Convert.ToInt32(reader["SesionId"]),
                            NumeroEspacio = Convert.ToInt32(reader["NumeroEspacio"]),
                            NumeroPlaca = reader["NumeroPlaca"].ToString(),
                            UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"]),
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            HoraInicio = Convert.ToDateTime(reader["HoraInicio"]),
                            TarifaAplicada = Convert.ToDecimal(reader["TarifaAplicada"]),
                            Estado = reader["Estado"].ToString()
                        };
                    }
                }
            }

            return null;
        }

        public void FinalizarSesion(int sesionId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spFinalizarSesion", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inSesionId", sesionId);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public List<SesionDTO> ObtenerHistorialPorUsuario(int usuarioConductorId)
        {
            var lista = new List<SesionDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spObtenerHistorialSesiones", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inUsuarioConductorId", usuarioConductorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new SesionDTO
                        {
                            SesionId = Convert.ToInt32(reader["SesionId"]),
                            NumeroEspacio = Convert.ToInt32(reader["NumeroEspacio"]),
                            NumeroPlaca = reader["NumeroPlaca"].ToString(),
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            HoraInicio = Convert.ToDateTime(reader["HoraInicio"]),
                            HoraFin = reader["HoraFin"] == DBNull.Value ? null : Convert.ToDateTime(reader["HoraFin"]),
                            TarifaAplicada = Convert.ToDecimal(reader["TarifaAplicada"]),
                            CostoTotal = reader["CostoTotal"] == DBNull.Value ? null : Convert.ToDecimal(reader["CostoTotal"]),
                            Estado = reader["Estado"].ToString()
                        });
                    }
                }
            }

            return lista;
        }
    }
}
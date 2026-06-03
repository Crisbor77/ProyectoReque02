using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;
using System.Data;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class ReporteRepository
    {
        private readonly ConexionAzure _conexion;

        public ReporteRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public ReporteDTO ObtenerResumen(int administradorId, DateTime fechaInicio, DateTime fechaFin)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spObtenerResumenReporte", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inAdministradorId", administradorId);
                cmd.Parameters.AddWithValue("@inFechaInicio", fechaInicio);
                cmd.Parameters.AddWithValue("@inFechaFin", fechaFin);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    if (reader.Read())
                    {
                        return new ReporteDTO
                        {
                            TotalSesiones = Convert.ToInt32(reader["TotalSesiones"]),
                            TotalIngresos = Convert.ToDecimal(reader["TotalIngresos"]),
                            TotalMultas = Convert.ToInt32(reader["TotalMultas"])
                        };
                    }
                }
            }

            return new ReporteDTO();
        }

        public List<ReporteZonaDTO> ObtenerIngresosPorZona(int administradorId, DateTime fechaInicio, DateTime fechaFin)
        {
            var lista = new List<ReporteZonaDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spObtenerIngresosPorZona", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inAdministradorId", administradorId);
                cmd.Parameters.AddWithValue("@inFechaInicio", fechaInicio);
                cmd.Parameters.AddWithValue("@inFechaFin", fechaFin);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new ReporteZonaDTO
                        {
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            NombreZona = reader["NombreZona"].ToString(),
                            TotalSesiones = Convert.ToInt32(reader["TotalSesiones"]),
                            IngresosPorZona = Convert.ToDecimal(reader["IngresosPorZona"])
                        });
                    }
                }
            }

            return lista;
        }
    }
}
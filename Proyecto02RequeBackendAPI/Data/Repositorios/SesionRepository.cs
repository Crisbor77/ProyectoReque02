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
            using (var cmd = new SqlCommand(@"
                EXEC dbo.spIniciarSesion
                    @inNumeroEspacio = @NumeroEspacio,
                    @inNumeroPlaca   = @NumeroPlaca,
                    @inUsuarioConductorId = @UsuarioId,
                    @inZonaId        = @ZonaId;
                -- Actualizar hora de expiración si se proporcionó
                IF @HoraExpiracion IS NOT NULL
                    UPDATE SesionesParqueo SET HoraExpiracion = @HoraExpiracion
                    WHERE NumeroEspacio = @NumeroEspacio AND NumeroPlaca = @NumeroPlaca AND Estado = 'Activa'",
                conexion))
            {
                cmd.Parameters.AddWithValue("@NumeroEspacio", sesion.NumeroEspacio);
                cmd.Parameters.AddWithValue("@NumeroPlaca", sesion.NumeroPlaca);
                cmd.Parameters.AddWithValue("@UsuarioId", sesion.UsuarioConductorId);
                cmd.Parameters.AddWithValue("@ZonaId", sesion.ZonaId);
                cmd.Parameters.AddWithValue("@HoraExpiracion", (object?)sesion.HoraExpiracion ?? DBNull.Value);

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
                        var tarifaAplicada = Convert.ToDecimal(reader["TarifaAplicada"]);
                        var horaInicio = Convert.ToDateTime(reader["HoraInicio"]);

                        // Calcular costo en tiempo real: minutos transcurridos * (tarifa / 60)
                        var minutosTranscurridos = (decimal)(DateTime.UtcNow - horaInicio).TotalMinutes;
                        var costoActual = Math.Round(minutosTranscurridos * (tarifaAplicada / 60), 2);

                        return new SesionDTO
                        {
                            SesionId = Convert.ToInt32(reader["SesionId"]),
                            NumeroEspacio = Convert.ToInt32(reader["NumeroEspacio"]),
                            NumeroPlaca = reader["NumeroPlaca"].ToString()!,
                            UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"]),
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            HoraInicio = horaInicio,
                            HoraExpiracion = reader.HasColumn("HoraExpiracion") && reader["HoraExpiracion"] != DBNull.Value
                                ? Convert.ToDateTime(reader["HoraExpiracion"])
                                : null,
                            TarifaAplicada = tarifaAplicada,
                            CostoActual = costoActual,
                            Estado = reader["Estado"].ToString()!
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
                            NumeroPlaca = reader["NumeroPlaca"].ToString()!,
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            HoraInicio = Convert.ToDateTime(reader["HoraInicio"]),
                            HoraFin = reader["HoraFin"] == DBNull.Value ? null : Convert.ToDateTime(reader["HoraFin"]),
                            TarifaAplicada = Convert.ToDecimal(reader["TarifaAplicada"]),
                            CostoTotal = reader["CostoTotal"] == DBNull.Value ? null : Convert.ToDecimal(reader["CostoTotal"]),
                            Estado = reader["Estado"].ToString()!
                        });
                    }
                }
            }

            return lista;
        }

        // Historial enriquecido con nombre de zona y tiempo calculado — para el frontend Android
        public List<HistorialSesionDTO> ObtenerHistorialFormateado(int usuarioConductorId)
        {
            var lista = new List<HistorialSesionDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                SELECT
                    sp.SesionId,
                    FORMAT(sp.HoraInicio, 'yyyy-MM-dd') AS Fecha,
                    sp.NumeroPlaca,
                    ISNULL(z.Nombre, 'Zona') AS NombreZona,
                    ISNULL(sp.CostoTotal, 0) AS CostoTotal,
                    CONVERT(varchar, sp.NumeroEspacio) AS NumeroEspacio,
                    CASE
                        WHEN sp.HoraFin IS NOT NULL THEN
                            CAST(DATEDIFF(SECOND, sp.HoraInicio, sp.HoraFin) / 3600 AS varchar) + ':' +
                            RIGHT('0' + CAST((DATEDIFF(SECOND, sp.HoraInicio, sp.HoraFin) % 3600) / 60 AS varchar), 2) + ':' +
                            RIGHT('0' + CAST(DATEDIFF(SECOND, sp.HoraInicio, sp.HoraFin) % 60 AS varchar), 2)
                        ELSE '00:00:00'
                    END AS TiempoTranscurrido
                FROM SesionesParqueo sp
                LEFT JOIN Zonas z ON sp.ZonaId = z.ZonaId
                WHERE sp.UsuarioConductorId = @UsuarioId AND sp.Estado = 'Finalizada'
                ORDER BY sp.HoraInicio DESC",
                conexion))
            {
                cmd.Parameters.AddWithValue("@UsuarioId", usuarioConductorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new HistorialSesionDTO
                        {
                            SesionId = Convert.ToInt32(reader["SesionId"]),
                            Fecha = reader["Fecha"].ToString()!,
                            NumeroPlaca = reader["NumeroPlaca"].ToString()!,
                            NombreZona = reader["NombreZona"].ToString()!,
                            TiempoTranscurrido = reader["TiempoTranscurrido"].ToString()!,
                            CostoTotal = Convert.ToDecimal(reader["CostoTotal"]),
                            Municipalidad = null,
                            NumeroEspacio = "#" + reader["NumeroEspacio"]?.ToString()
                        });
                    }
                }
            }

            return lista;
        }

        // Retorna sesiones activas con HoraExpiracion dentro de los próximos N minutos
        public List<SesionDTO> ObtenerSesionesPorVencer(int minutosAntes)
        {
            var lista = new List<SesionDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                SELECT SesionId, NumeroEspacio, NumeroPlaca, UsuarioConductorId, ZonaId, HoraInicio, TarifaAplicada, Estado
                FROM SesionesParqueo
                WHERE Estado = 'Activa'
                  AND HoraExpiracion IS NOT NULL
                  AND HoraExpiracion <= DATEADD(MINUTE, @Minutos, GETDATE())
                  AND ISNULL(Notificado, 0) = 0",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Minutos", minutosAntes);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new SesionDTO
                        {
                            SesionId = Convert.ToInt32(reader["SesionId"]),
                            NumeroEspacio = Convert.ToInt32(reader["NumeroEspacio"]),
                            NumeroPlaca = reader["NumeroPlaca"].ToString()!,
                            UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"]),
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            HoraInicio = Convert.ToDateTime(reader["HoraInicio"]),
                            TarifaAplicada = Convert.ToDecimal(reader["TarifaAplicada"]),
                            Estado = reader["Estado"].ToString()!
                        });
                    }
                }
            }

            return lista;
        }

        public void MarcarSesionNotificada(int sesionId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "UPDATE SesionesParqueo SET Notificado = 1 WHERE SesionId = @Id",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Id", sesionId);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }
    }
}

// Extensión para verificar si un SqlDataReader tiene una columna determinada
public static class SqlDataReaderExtensions
{
    public static bool HasColumn(this SqlDataReader reader, string columnName)
    {
        for (int i = 0; i < reader.FieldCount; i++)
        {
            if (reader.GetName(i).Equals(columnName, StringComparison.OrdinalIgnoreCase))
                return true;
        }
        return false;
    }
}

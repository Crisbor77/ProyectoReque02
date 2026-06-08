using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;
using System.Data;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class ZonaRepository
    {
        private readonly ConexionAzure _conexion;

        public ZonaRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public void RegistrarZona(ZonaDTO zona)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                INSERT INTO Zonas (Nombre, NumeroEspacios, TarifaPorHora, HorarioOperacion, Activa, AdministradorId, Latitud, Longitud)
                VALUES (@Nombre, @NumeroEspacios, @TarifaPorHora, @HorarioOperacion, 1, @AdministradorId, @Latitud, @Longitud)",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Nombre", zona.Nombre);
                cmd.Parameters.AddWithValue("@NumeroEspacios", zona.NumeroEspacios);
                cmd.Parameters.AddWithValue("@TarifaPorHora", zona.TarifaPorHora);
                cmd.Parameters.AddWithValue("@HorarioOperacion", zona.HorarioOperacion);
                cmd.Parameters.AddWithValue("@AdministradorId", zona.AdministradorId);
                cmd.Parameters.AddWithValue("@Latitud", (object?)zona.Latitud ?? DBNull.Value);
                cmd.Parameters.AddWithValue("@Longitud", (object?)zona.Longitud ?? DBNull.Value);

                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public List<ZonaDTO> ObtenerZonasPorMunicipalidad(int administradorId)
        {
            var lista = new List<ZonaDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                SELECT ZonaId, Nombre, NumeroEspacios, TarifaPorHora, HorarioOperacion, Activa, AdministradorId,
                       ISNULL(Latitud, NULL) AS Latitud, ISNULL(Longitud, NULL) AS Longitud
                FROM Zonas WHERE AdministradorId = @AdminId",
                conexion))
            {
                cmd.Parameters.AddWithValue("@AdminId", administradorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(MapearZona(reader));
                    }
                }
            }

            return lista;
        }

        public List<ZonaCercanaDTO> ObtenerZonasCercanas(double latUsuario, double lngUsuario, double radioKm = 5)
        {
            var todasZonas = new List<ZonaDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                SELECT ZonaId, Nombre, NumeroEspacios, TarifaPorHora, HorarioOperacion, Activa, AdministradorId, Latitud, Longitud
                FROM Zonas WHERE Activa = 1 AND Latitud IS NOT NULL AND Longitud IS NOT NULL",
                conexion))
            {
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        todasZonas.Add(MapearZona(reader));
                    }
                }
            }

            return todasZonas
                .Select(z => new ZonaCercanaDTO
                {
                    ZonaId = z.ZonaId,
                    Nombre = z.Nombre,
                    NumeroEspacios = z.NumeroEspacios,
                    TarifaPorHora = z.TarifaPorHora,
                    HorarioOperacion = z.HorarioOperacion,
                    Activa = z.Activa,
                    AdministradorId = z.AdministradorId,
                    Latitud = z.Latitud,
                    Longitud = z.Longitud,
                    DistanciaKm = CalcularDistanciaHaversine(latUsuario, lngUsuario, z.Latitud!.Value, z.Longitud!.Value)
                })
                .Where(z => z.DistanciaKm <= radioKm)
                .OrderBy(z => z.DistanciaKm)
                .ToList();
        }

        public bool ActualizarZona(int zonaId, ZonaDTO datos)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                UPDATE Zonas
                SET Nombre = @Nombre, NumeroEspacios = @NumeroEspacios, HorarioOperacion = @HorarioOperacion,
                    Latitud = @Latitud, Longitud = @Longitud
                WHERE ZonaId = @ZonaId",
                conexion))
            {
                cmd.Parameters.AddWithValue("@ZonaId", zonaId);
                cmd.Parameters.AddWithValue("@Nombre", datos.Nombre);
                cmd.Parameters.AddWithValue("@NumeroEspacios", datos.NumeroEspacios);
                cmd.Parameters.AddWithValue("@HorarioOperacion", datos.HorarioOperacion);
                cmd.Parameters.AddWithValue("@Latitud", (object?)datos.Latitud ?? DBNull.Value);
                cmd.Parameters.AddWithValue("@Longitud", (object?)datos.Longitud ?? DBNull.Value);

                conexion.Open();
                return cmd.ExecuteNonQuery() > 0;
            }
        }

        public void ActualizarTarifa(int zonaId, decimal nuevaTarifa)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                conexion.Open();

                // Leer tarifa actual para guardar en historial
                decimal tarifaAnterior = 0;
                using (var cmdSelect = new SqlCommand("SELECT TarifaPorHora FROM Zonas WHERE ZonaId = @ZonaId", conexion))
                {
                    cmdSelect.Parameters.AddWithValue("@ZonaId", zonaId);
                    var result = cmdSelect.ExecuteScalar();
                    if (result != null && result != DBNull.Value)
                        tarifaAnterior = Convert.ToDecimal(result);
                }

                // Registrar el cambio en el historial
                using (var cmdHistorial = new SqlCommand(@"
                    INSERT INTO HistorialTarifas (ZonaId, TarifaAnterior, TarifaNueva, FechaCambio)
                    VALUES (@ZonaId, @TarifaAnterior, @TarifaNueva, GETDATE())", conexion))
                {
                    cmdHistorial.Parameters.AddWithValue("@ZonaId", zonaId);
                    cmdHistorial.Parameters.AddWithValue("@TarifaAnterior", tarifaAnterior);
                    cmdHistorial.Parameters.AddWithValue("@TarifaNueva", nuevaTarifa);
                    cmdHistorial.ExecuteNonQuery();
                }

                // Actualizar la tarifa en la zona
                using (var cmdUpdate = new SqlCommand("dbo.spActualizarTarifaZona", conexion))
                {
                    cmdUpdate.CommandType = CommandType.StoredProcedure;
                    cmdUpdate.Parameters.AddWithValue("@inZonaId", zonaId);
                    cmdUpdate.Parameters.AddWithValue("@inNuevaTarifa", nuevaTarifa);
                    cmdUpdate.ExecuteNonQuery();
                }
            }
        }

        public List<HistorialTarifaDTO> GetHistorialTarifa(int zonaId)
        {
            var lista = new List<HistorialTarifaDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                SELECT TOP 10 HistorialId, ZonaId, TarifaAnterior, TarifaNueva, FechaCambio
                FROM HistorialTarifas
                WHERE ZonaId = @ZonaId
                ORDER BY FechaCambio DESC", conexion))
            {
                cmd.Parameters.AddWithValue("@ZonaId", zonaId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new HistorialTarifaDTO
                        {
                            HistorialId = Convert.ToInt32(reader["HistorialId"]),
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            TarifaAnterior = Convert.ToDecimal(reader["TarifaAnterior"]),
                            TarifaNueva = Convert.ToDecimal(reader["TarifaNueva"]),
                            FechaCambio = Convert.ToDateTime(reader["FechaCambio"])
                        });
                    }
                }
            }

            return lista;
        }

        public void DesactivarZona(int zonaId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spDesactivarZona", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inZonaId", zonaId);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public void ActivarZona(int zonaId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("UPDATE Zonas SET Activa = 1 WHERE ZonaId = @ZonaId", conexion))
            {
                cmd.Parameters.AddWithValue("@ZonaId", zonaId);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        private static ZonaDTO MapearZona(SqlDataReader reader)
        {
            return new ZonaDTO
            {
                ZonaId = Convert.ToInt32(reader["ZonaId"]),
                Nombre = reader["Nombre"].ToString()!,
                NumeroEspacios = Convert.ToInt32(reader["NumeroEspacios"]),
                TarifaPorHora = Convert.ToDecimal(reader["TarifaPorHora"]),
                HorarioOperacion = reader["HorarioOperacion"].ToString()!,
                Activa = Convert.ToBoolean(reader["Activa"]),
                AdministradorId = Convert.ToInt32(reader["AdministradorId"]),
                Latitud = reader["Latitud"] == DBNull.Value ? null : Convert.ToDouble(reader["Latitud"]),
                Longitud = reader["Longitud"] == DBNull.Value ? null : Convert.ToDouble(reader["Longitud"])
            };
        }

        // Fórmula de Haversine para calcular distancia entre dos puntos GPS
        private static double CalcularDistanciaHaversine(double lat1, double lon1, double lat2, double lon2)
        {
            const double R = 6371;
            var dLat = (lat2 - lat1) * Math.PI / 180;
            var dLon = (lon2 - lon1) * Math.PI / 180;
            var a = Math.Sin(dLat / 2) * Math.Sin(dLat / 2) +
                    Math.Cos(lat1 * Math.PI / 180) * Math.Cos(lat2 * Math.PI / 180) *
                    Math.Sin(dLon / 2) * Math.Sin(dLon / 2);
            return R * 2 * Math.Atan2(Math.Sqrt(a), Math.Sqrt(1 - a));
        }
    }
}

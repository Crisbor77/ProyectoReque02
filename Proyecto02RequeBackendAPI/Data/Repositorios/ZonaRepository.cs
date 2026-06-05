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
            using (var cmd = new SqlCommand("dbo.spRegistrarZona", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inNombre", zona.Nombre);
                cmd.Parameters.AddWithValue("@inNumeroEspacios", zona.NumeroEspacios);
                cmd.Parameters.AddWithValue("@inTarifaPorHora", zona.TarifaPorHora);
                cmd.Parameters.AddWithValue("@inHorarioOperacion", zona.HorarioOperacion);
                cmd.Parameters.AddWithValue("@inAdministradorId", zona.AdministradorId);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public List<ZonaDTO> ObtenerZonasPorMunicipalidad(int administradorId)
        {
            var lista = new List<ZonaDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spObtenerZonas", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inAdministradorId", administradorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new ZonaDTO
                        {
                            ZonaId = Convert.ToInt32(reader["ZonaId"]),
                            Nombre = reader["Nombre"].ToString(),
                            NumeroEspacios = Convert.ToInt32(reader["NumeroEspacios"]),
                            TarifaPorHora = Convert.ToDecimal(reader["TarifaPorHora"]),
                            HorarioOperacion = reader["HorarioOperacion"].ToString(),
                            Activa = Convert.ToBoolean(reader["Activa"]),
                            AdministradorId = Convert.ToInt32(reader["AdministradorId"])
                        });
                    }
                }
            }

            return lista;
        }

        public bool ActualizarZona(int zonaId, ZonaDTO datos)
        {
            using (var conexion = _conexion.ObtenerConexion())
            {
                string query = "UPDATE Zonas SET Nombre = @Nombre, NumeroEspacios = @NumeroEspacios, HorarioOperacion = @HorarioOperacion WHERE ZonaId = @ZonaId";
                using (var cmd = new SqlCommand(query, conexion))
                {
                    cmd.Parameters.AddWithValue("@ZonaId", zonaId);
                    cmd.Parameters.AddWithValue("@Nombre", datos.Nombre);
                    cmd.Parameters.AddWithValue("@NumeroEspacios", datos.NumeroEspacios);
                    cmd.Parameters.AddWithValue("@HorarioOperacion", datos.HorarioOperacion);
                    conexion.Open();
                    int filas = cmd.ExecuteNonQuery();
                    return filas > 0;
                }
            }
        }

        public void ActualizarTarifa(int zonaId, decimal nuevaTarifa)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spActualizarTarifaZona", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inZonaId", zonaId);
                cmd.Parameters.AddWithValue("@inNuevaTarifa", nuevaTarifa);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }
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
    }
}
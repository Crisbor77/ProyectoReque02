using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class MunicipalidadRepository
    {
        private readonly ConexionAzure _conexion;

        public MunicipalidadRepository(ConexionAzure conexion)
        {
            _conexion = conexion;
        }

        public List<MunicipalidadDTO> ObtenerTodas()
        {
            var lista = new List<MunicipalidadDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                SELECT uc.UsuarioConductorId AS MunicipalidadId,
                       CONCAT(uc.Nombre, ' ', uc.Apellido1) AS Nombre,
                       ISNULL(COUNT(z.ZonaId), 0) AS CantidadZonas
                FROM UsuariosConductores uc
                LEFT JOIN Zonas z ON z.AdministradorId = uc.UsuarioConductorId AND z.Activa = 1
                WHERE uc.Rol = 'Administrador'
                GROUP BY uc.UsuarioConductorId, uc.Nombre, uc.Apellido1
                ORDER BY Nombre",
                conexion))
            {
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new MunicipalidadDTO
                        {
                            MunicipalidadId = Convert.ToInt32(reader["MunicipalidadId"]),
                            Nombre = reader["Nombre"].ToString()!,
                            CantidadZonas = Convert.ToInt32(reader["CantidadZonas"])
                        });
                    }
                }
            }

            return lista;
        }
    }
}

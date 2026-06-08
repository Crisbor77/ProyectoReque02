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

        public List<VehiculoDTO> ObtenerVehiculosPorUsuario(int usuarioConductorId)
        {
            var lista = new List<VehiculoDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "SELECT NumeroPlaca, MarcaVehiculo, ModeloVehiculo, UsuarioConductorId FROM VehiculosRegistrados WHERE UsuarioConductorId = @usuarioId",
                conexion))
            {
                cmd.Parameters.AddWithValue("@usuarioId", usuarioConductorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new VehiculoDTO
                        {
                            NumeroPlaca = reader["NumeroPlaca"].ToString()!,
                            MarcaVehiculo = reader["MarcaVehiculo"].ToString()!,
                            ModeloVehiculo = reader["ModeloVehiculo"].ToString()!,
                            UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"])
                        });
                    }
                }
            }

            return lista;
        }

        public bool EditarVehiculo(string numeroPlaca, VehiculoDTO datos)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "UPDATE VehiculosRegistrados SET MarcaVehiculo = @Marca, ModeloVehiculo = @Modelo WHERE NumeroPlaca = @Placa",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Placa", numeroPlaca);
                cmd.Parameters.AddWithValue("@Marca", datos.MarcaVehiculo);
                cmd.Parameters.AddWithValue("@Modelo", datos.ModeloVehiculo);

                conexion.Open();
                return cmd.ExecuteNonQuery() > 0;
            }
        }

        public bool TieneMultasPendientes(string numeroPlaca)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "SELECT COUNT(*) FROM Multas WHERE NumeroPlaca = @Placa AND Estado = 'Pendiente'",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Placa", numeroPlaca);
                conexion.Open();
                return Convert.ToInt32(cmd.ExecuteScalar()) > 0;
            }
        }

        public bool EliminarVehiculo(string numeroPlaca)
        {
            if (TieneMultasPendientes(numeroPlaca))
                throw new InvalidOperationException("No se puede eliminar el vehículo porque tiene multas pendientes de pago.");

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "DELETE FROM VehiculosRegistrados WHERE NumeroPlaca = @NumeroPlaca",
                conexion))
            {
                cmd.Parameters.AddWithValue("@NumeroPlaca", numeroPlaca);
                conexion.Open();
                return cmd.ExecuteNonQuery() > 0;
            }
        }
    }
}

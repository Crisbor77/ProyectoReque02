using Microsoft.Data.SqlClient;
using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Models.DTOs;
using System.Data;

namespace Proyecto02RequeBackendAPI.Data.Repositorios
{
    public class PagoRepository
    {
        private readonly ConexionAzure _conexion;
        private readonly SesionRepository _sesionRepository;
        private readonly MultaRepository _multaRepository;

        public PagoRepository(ConexionAzure conexion, SesionRepository sesionRepository, MultaRepository multaRepository)
        {
            _conexion = conexion;
            _sesionRepository = sesionRepository;
            _multaRepository = multaRepository;
        }

        public void RegistrarPago(PagoDTO pago)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spRegistrarPago", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inUsuarioConductorId", pago.UsuarioConductorId);
                cmd.Parameters.AddWithValue("@inTipoReferencia", pago.TipoReferencia);
                cmd.Parameters.AddWithValue("@inReferenciaId", pago.ReferenciaId);
                cmd.Parameters.AddWithValue("@inMonto", pago.Monto);
                cmd.Parameters.AddWithValue("@inMetodoPago", pago.MetodoPago);
                conexion.Open();
                cmd.ExecuteNonQuery();
            }

            // Después de registrar el pago, actualiza el estado del origen
            if (pago.TipoReferencia == "Sesion")
                _sesionRepository.FinalizarSesion(pago.ReferenciaId);
            else if (pago.TipoReferencia == "Multa")
                _multaRepository.MarcarMultaPagada(pago.ReferenciaId);
        }

        public List<PagoDTO> ObtenerHistorialPagos(int usuarioConductorId)
        {
            var lista = new List<PagoDTO>();

            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand("dbo.spObtenerHistorialPagos", conexion))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                cmd.Parameters.AddWithValue("@inUsuarioConductorId", usuarioConductorId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        lista.Add(new PagoDTO
                        {
                            PagoId = Convert.ToInt32(reader["PagoId"]),
                            UsuarioConductorId = Convert.ToInt32(reader["UsuarioConductorId"]),
                            TipoReferencia = reader["TipoReferencia"].ToString(),
                            ReferenciaId = Convert.ToInt32(reader["ReferenciaId"]),
                            Monto = Convert.ToDecimal(reader["Monto"]),
                            MetodoPago = reader["MetodoPago"].ToString(),
                            FechaPago = Convert.ToDateTime(reader["FechaPago"]),
                            Estado = reader["Estado"].ToString()
                        });
                    }
                }
            }

            return lista;
        }
    }
}
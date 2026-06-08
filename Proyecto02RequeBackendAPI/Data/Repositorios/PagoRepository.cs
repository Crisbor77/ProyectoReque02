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

        public ComprobanteDTO RegistrarPago(PagoDTO pago)
        {
            int pagoId;

            using (var conexion = _conexion.ObtenerConexion())
            {
                conexion.Open();

                // Ejecutar el SP de pago
                using (var cmdPago = new SqlCommand("dbo.spRegistrarPago", conexion))
                {
                    cmdPago.CommandType = CommandType.StoredProcedure;
                    cmdPago.Parameters.AddWithValue("@inUsuarioConductorId", pago.UsuarioConductorId);
                    cmdPago.Parameters.AddWithValue("@inTipoReferencia", pago.TipoReferencia);
                    cmdPago.Parameters.AddWithValue("@inReferenciaId", pago.ReferenciaId);
                    cmdPago.Parameters.AddWithValue("@inMonto", pago.Monto);
                    cmdPago.Parameters.AddWithValue("@inMetodoPago", pago.MetodoPago);
                    cmdPago.ExecuteNonQuery();
                }

                // SCOPE_IDENTITY() no funciona después de EXEC sp, hay que consultar directamente
                using (var cmdId = new SqlCommand(
                    "SELECT TOP 1 PagoId FROM Pagos WHERE UsuarioConductorId = @Id ORDER BY PagoId DESC",
                    conexion))
                {
                    cmdId.Parameters.AddWithValue("@Id", pago.UsuarioConductorId);
                    var resultado = cmdId.ExecuteScalar();
                    pagoId = resultado != null && resultado != DBNull.Value
                        ? Convert.ToInt32(resultado)
                        : 0;
                }
            }

            // Actualizar estado del origen
            string numeroPlaca = "";
            string nombreZona = "";
            int numeroEspacio = 0;

            if (pago.TipoReferencia == "Sesion")
            {
                var detalles = ObtenerDetallesSesion(pago.ReferenciaId);
                numeroPlaca = detalles.placa;
                nombreZona = detalles.zona;
                numeroEspacio = detalles.espacio;
                _sesionRepository.FinalizarSesion(pago.ReferenciaId);
            }
            else if (pago.TipoReferencia == "Multa")
            {
                var detalles = ObtenerDetallesMulta(pago.ReferenciaId);
                numeroPlaca = detalles.placa;
                numeroEspacio = detalles.espacio;
                nombreZona = "N/A";
                _multaRepository.MarcarMultaPagada(pago.ReferenciaId);
            }

            return new ComprobanteDTO
            {
                PagoId = pagoId,
                TipoReferencia = pago.TipoReferencia,
                Monto = pago.Monto,
                MetodoPago = pago.MetodoPago,
                FechaPago = DateTime.Now,
                NumeroPlaca = numeroPlaca,
                NombreZona = nombreZona,
                NumeroEspacio = numeroEspacio,
                Estado = "Completado"
            };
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
                            TipoReferencia = reader["TipoReferencia"].ToString()!,
                            ReferenciaId = Convert.ToInt32(reader["ReferenciaId"]),
                            Monto = Convert.ToDecimal(reader["Monto"]),
                            MetodoPago = reader["MetodoPago"].ToString()!,
                            FechaPago = Convert.ToDateTime(reader["FechaPago"]),
                            Estado = reader["Estado"].ToString()!
                        });
                    }
                }
            }

            return lista;
        }

        private (string placa, string zona, int espacio) ObtenerDetallesSesion(int sesionId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(@"
                SELECT sp.NumeroPlaca, sp.NumeroEspacio, ISNULL(z.Nombre, 'Zona') AS NombreZona
                FROM SesionesParqueo sp
                LEFT JOIN Zonas z ON sp.ZonaId = z.ZonaId
                WHERE sp.SesionId = @Id",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Id", sesionId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    if (reader.Read())
                        return (
                            reader["NumeroPlaca"].ToString()!,
                            reader["NombreZona"].ToString()!,
                            Convert.ToInt32(reader["NumeroEspacio"])
                        );
                }
            }

            return ("", "", 0);
        }

        private (string placa, int espacio) ObtenerDetallesMulta(int multaId)
        {
            using (var conexion = _conexion.ObtenerConexion())
            using (var cmd = new SqlCommand(
                "SELECT NumeroPlaca, NumeroEspacio FROM Multas WHERE MultaId = @Id",
                conexion))
            {
                cmd.Parameters.AddWithValue("@Id", multaId);
                conexion.Open();

                using (var reader = cmd.ExecuteReader())
                {
                    if (reader.Read())
                        return (
                            reader["NumeroPlaca"].ToString()!,
                            Convert.ToInt32(reader["NumeroEspacio"])
                        );
                }
            }

            return ("", 0);
        }
    }
}

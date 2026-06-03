namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class PagoDTO
    {
        public int PagoId { get; set; }
        public int UsuarioConductorId { get; set; }
        public string TipoReferencia { get; set; } // "Sesion" o "Multa"
        public int ReferenciaId { get; set; }      // SesionId o MultaId
        public decimal Monto { get; set; }
        public string MetodoPago { get; set; }     // "Credito" o "Debito"
        public DateTime FechaPago { get; set; }
        public string Estado { get; set; }         // "Completado", "Fallido"
    }
}
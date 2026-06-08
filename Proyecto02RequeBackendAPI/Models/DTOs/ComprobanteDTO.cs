namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class ComprobanteDTO
    {
        public int PagoId { get; set; }
        public string TipoReferencia { get; set; }
        public decimal Monto { get; set; }
        public string MetodoPago { get; set; }
        public DateTime FechaPago { get; set; }
        public string NumeroPlaca { get; set; }
        public string NombreZona { get; set; }
        public int NumeroEspacio { get; set; }
        public string Estado { get; set; }
    }
}

namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class SesionDTO
    {
        public int SesionId { get; set; }
        public int NumeroEspacio { get; set; }
        public string NumeroPlaca { get; set; }
        public int UsuarioConductorId { get; set; }
        public int ZonaId { get; set; }
        public DateTime HoraInicio { get; set; }
        public DateTime? HoraFin { get; set; }
        public DateTime? HoraExpiracion { get; set; }
        public decimal TarifaAplicada { get; set; }
        public decimal? CostoTotal { get; set; }
        public decimal? CostoActual { get; set; }
        public string Estado { get; set; }
    }
}
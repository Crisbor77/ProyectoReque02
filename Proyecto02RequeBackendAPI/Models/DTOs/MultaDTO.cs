namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class MultaDTO
    {
        public int MultaId { get; set; }
        public int NumeroEspacio { get; set; }
        public string NumeroPlaca { get; set; }
        public int UsuarioConductorId { get; set; }
        public DateTime FechaHora { get; set; }
        public decimal Monto { get; set; }
        public string Estado { get; set; } 
    }
}
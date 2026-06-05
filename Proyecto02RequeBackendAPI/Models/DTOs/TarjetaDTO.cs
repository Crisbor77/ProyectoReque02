namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class TarjetaDTO
    {
        public int Id { get; set; }
        public int UsuarioConductorId { get; set; }
        public string Numero { get; set; }
        public string FechaVencimiento { get; set; }
        public string Cvc { get; set; }
    }
}

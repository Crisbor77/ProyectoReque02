namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class VehiculoDTO
    {
        public string NumeroPlaca { get; set; }
        public string MarcaVehiculo { get; set; }
        public string ModeloVehiculo { get; set; }
        public int UsuarioConductorId { get; set; }
    }
}
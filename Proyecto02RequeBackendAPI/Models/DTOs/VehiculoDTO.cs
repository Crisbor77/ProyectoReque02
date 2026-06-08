using System.Text.Json.Serialization;

namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class VehiculoDTO
    {
        [JsonPropertyName("numeroPlaca")]
        public string NumeroPlaca { get; set; }

        [JsonPropertyName("marca")]
        public string MarcaVehiculo { get; set; }

        [JsonPropertyName("modelo")]
        public string ModeloVehiculo { get; set; }

        [JsonPropertyName("idUsuario")]
        public int UsuarioConductorId { get; set; }
    }
}

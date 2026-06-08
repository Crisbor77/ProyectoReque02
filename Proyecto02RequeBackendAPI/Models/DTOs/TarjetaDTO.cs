using System.Text.Json.Serialization;

namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class TarjetaDTO
    {
        [JsonPropertyName("id")]
        public int Id { get; set; }

        // El frontend Android envía/lee este campo como "idUsuario"
        [JsonPropertyName("idUsuario")]
        public int UsuarioConductorId { get; set; }

        [JsonPropertyName("numero")]
        public string Numero { get; set; }

        // El frontend Android envía/lee este campo como "fechaExpiracion"
        [JsonPropertyName("fechaExpiracion")]
        public string FechaVencimiento { get; set; }

        // El frontend Android envía/lee este campo como "cvv"
        [JsonPropertyName("cvv")]
        public string Cvc { get; set; }
    }
}

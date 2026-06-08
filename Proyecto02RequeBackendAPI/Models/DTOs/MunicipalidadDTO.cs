using System.Text.Json.Serialization;

namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class MunicipalidadDTO
    {
        [JsonPropertyName("id")]
        public int MunicipalidadId { get; set; }

        [JsonPropertyName("nombre")]
        public string Nombre { get; set; }

        [JsonPropertyName("cantidadZonas")]
        public int CantidadZonas { get; set; }
    }
}

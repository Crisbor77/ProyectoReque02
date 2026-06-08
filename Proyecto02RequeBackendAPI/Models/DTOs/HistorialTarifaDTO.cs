using System.Text.Json.Serialization;

namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class HistorialTarifaDTO
    {
        [JsonPropertyName("historialId")]
        public int HistorialId { get; set; }

        [JsonPropertyName("zonaId")]
        public int ZonaId { get; set; }

        [JsonPropertyName("tarifaAnterior")]
        public decimal TarifaAnterior { get; set; }

        [JsonPropertyName("tarifaNueva")]
        public decimal TarifaNueva { get; set; }

        [JsonPropertyName("fechaCambio")]
        public DateTime FechaCambio { get; set; }
    }
}

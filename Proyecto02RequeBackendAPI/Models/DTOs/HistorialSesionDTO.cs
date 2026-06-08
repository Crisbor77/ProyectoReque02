using System.Text.Json.Serialization;

namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class HistorialSesionDTO
    {
        [JsonPropertyName("id")]
        public int SesionId { get; set; }

        [JsonPropertyName("fecha")]
        public string Fecha { get; set; }

        [JsonPropertyName("placa")]
        public string NumeroPlaca { get; set; }

        [JsonPropertyName("zona")]
        public string NombreZona { get; set; }

        [JsonPropertyName("tiempo")]
        public string TiempoTranscurrido { get; set; }

        [JsonPropertyName("total")]
        public decimal CostoTotal { get; set; }

        [JsonPropertyName("municipalidad")]
        public string? Municipalidad { get; set; }

        [JsonPropertyName("espacio")]
        public string? NumeroEspacio { get; set; }
    }
}

using System.Text.Json.Serialization;

namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class ZonaDTO
    {
        [JsonPropertyName("id")]
        public int ZonaId { get; set; }

        [JsonPropertyName("nombre")]
        public string Nombre { get; set; }

        [JsonPropertyName("espaciosTotales")]
        public int NumeroEspacios { get; set; }

        [JsonPropertyName("precioPorHora")]
        public decimal TarifaPorHora { get; set; }

        [JsonPropertyName("horario")]
        public string HorarioOperacion { get; set; }

        [JsonPropertyName("activa")]
        public bool Activa { get; set; }

        // El administradorId es el userId del admin que representa la municipalidad
        [JsonPropertyName("idMunicipalidad")]
        public int AdministradorId { get; set; }

        [JsonPropertyName("latitud")]
        public double? Latitud { get; set; }

        [JsonPropertyName("longitud")]
        public double? Longitud { get; set; }
    }
}

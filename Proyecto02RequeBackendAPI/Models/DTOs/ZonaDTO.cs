namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class ZonaDTO
    {
        public int ZonaId { get; set; }
        public string Nombre { get; set; }
        public int NumeroEspacios { get; set; }
        public decimal TarifaPorHora { get; set; }
        public string HorarioOperacion { get; set; }
        public bool Activa { get; set; }
        public int AdministradorId { get; set; }
    }
}
namespace Proyecto02RequeBackendAPI.Models.DTOs
{
    public class ReporteDTO
    {
        public int TotalSesiones { get; set; }
        public decimal TotalIngresos { get; set; }
        public int TotalMultas { get; set; }
    }

    public class ReporteZonaDTO
    {
        public int ZonaId { get; set; }
        public string NombreZona { get; set; }
        public int TotalSesiones { get; set; }
        public decimal IngresosPorZona { get; set; }
    }

    public class ReporteFiltroDTO
    {
        public int AdministradorId { get; set; }
        public DateTime FechaInicio { get; set; }
        public DateTime FechaFin { get; set; }
    }
}
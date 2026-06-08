using Proyecto02RequeBackendAPI.Data.Repositorios;

namespace Proyecto02RequeBackendAPI.Services
{
    public class SesionExpiryService : BackgroundService
    {
        private readonly IServiceProvider _serviceProvider;
        private readonly ILogger<SesionExpiryService> _logger;

        public SesionExpiryService(IServiceProvider serviceProvider, ILogger<SesionExpiryService> logger)
        {
            _serviceProvider = serviceProvider;
            _logger = logger;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            _logger.LogInformation("Servicio de notificaciones de sesión iniciado.");

            while (!stoppingToken.IsCancellationRequested)
            {
                try
                {
                    using var scope = _serviceProvider.CreateScope();
                    var sesionRepo = scope.ServiceProvider.GetRequiredService<SesionRepository>();
                    var conductorRepo = scope.ServiceProvider.GetRequiredService<ConductorRepository>();
                    var fcmService = scope.ServiceProvider.GetRequiredService<NotificacionFcmService>();

                    // Sesiones que vencen en los próximos 10 minutos y aún no se notificaron
                    var sesionesProximas = sesionRepo.ObtenerSesionesPorVencer(minutosAntes: 10);

                    foreach (var sesion in sesionesProximas)
                    {
                        var tokenFcm = conductorRepo.ObtenerTokenFcm(sesion.UsuarioConductorId);
                        if (!string.IsNullOrEmpty(tokenFcm))
                        {
                            await fcmService.EnviarNotificacionAsync(
                                tokenFcm,
                                "⚠️ Tu parqueo está por vencer",
                                $"Tu sesión en el espacio {sesion.NumeroEspacio} vence en 10 minutos.",
                                new { tipo = "vencimiento", sesionId = sesion.SesionId }
                            );

                            sesionRepo.MarcarSesionNotificada(sesion.SesionId);
                        }
                    }
                }
                catch (Exception ex)
                {
                    _logger.LogError(ex, "Error en el servicio de notificaciones de sesión");
                }

                await Task.Delay(TimeSpan.FromMinutes(1), stoppingToken);
            }
        }
    }
}

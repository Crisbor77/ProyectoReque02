using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;

namespace Proyecto02RequeBackendAPI.Services
{
    public class NotificacionFcmService
    {
        private readonly IHttpClientFactory _httpClientFactory;
        private readonly IConfiguration _configuration;
        private readonly ILogger<NotificacionFcmService> _logger;

        public NotificacionFcmService(
            IHttpClientFactory httpClientFactory,
            IConfiguration configuration,
            ILogger<NotificacionFcmService> logger)
        {
            _httpClientFactory = httpClientFactory;
            _configuration = configuration;
            _logger = logger;
        }

        public async Task EnviarNotificacionAsync(string tokenFcm, string titulo, string cuerpo, object? datosExtra = null)
        {
            var serverKey = _configuration["Fcm:ServerKey"];
            if (string.IsNullOrEmpty(serverKey) || serverKey == "REEMPLAZAR_CON_FIREBASE_SERVER_KEY")
            {
                _logger.LogWarning("FCM ServerKey no configurado. Notificación no enviada.");
                return;
            }

            try
            {
                var client = _httpClientFactory.CreateClient("fcm");
                client.DefaultRequestHeaders.Authorization =
                    new AuthenticationHeaderValue("key", $"={serverKey}");

                var mensaje = new
                {
                    to = tokenFcm,
                    notification = new { title = titulo, body = cuerpo },
                    data = datosExtra ?? new { tipo = "general" }
                };

                var content = new StringContent(
                    JsonSerializer.Serialize(mensaje),
                    Encoding.UTF8,
                    "application/json");

                var response = await client.PostAsync("https://fcm.googleapis.com/fcm/send", content);

                if (!response.IsSuccessStatusCode)
                    _logger.LogWarning("FCM respondió con código {Code}", response.StatusCode);
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error al enviar notificación FCM");
            }
        }
    }
}

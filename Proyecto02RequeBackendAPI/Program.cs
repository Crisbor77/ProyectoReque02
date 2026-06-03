using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Data.Repositorios;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container.
builder.Services.AddControllers();

// Learn more about configuring OpenAPI at https://aka.ms/aspnet/openapibuilder.Services.AddOpenApi();
builder.Services.AddOpenApi();

// Se agregan los repositorios
builder.Services.AddScoped<ConexionAzure>();
builder.Services.AddScoped<ConductorRepository>();
builder.Services.AddScoped<VehiculoRepository>();
builder.Services.AddScoped<ZonaRepository>();
builder.Services.AddScoped<SesionRepository>();
builder.Services.AddScoped<MultaRepository>();
builder.Services.AddScoped<PagoRepository>();
builder.Services.AddScoped<ReporteRepository>();

var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
}

app.UseHttpsRedirection();
app.UseAuthorization();
app.MapControllers();

app.Run();
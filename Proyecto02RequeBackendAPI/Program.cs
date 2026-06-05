using Proyecto02RequeBackendAPI.Data.Conexiones;
using Proyecto02RequeBackendAPI.Data.Repositorios;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddControllers();

// Swagger
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// CORS
builder.Services.AddCors(options =>
{
    options.AddPolicy("PermitirTodo", policy =>
    {
        policy.AllowAnyOrigin()
              .AllowAnyMethod()
              .AllowAnyHeader();
    });
});

// Repositorios
builder.Services.AddScoped<ConexionAzure>();
builder.Services.AddScoped<ConductorRepository>();
builder.Services.AddScoped<VehiculoRepository>();
builder.Services.AddScoped<ZonaRepository>();
builder.Services.AddScoped<SesionRepository>();
builder.Services.AddScoped<MultaRepository>();
builder.Services.AddScoped<PagoRepository>();
builder.Services.AddScoped<ReporteRepository>();
builder.Services.AddScoped<TarjetaRepository>();

var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseCors("PermitirTodo");
//app.UseHttpsRedirection();
app.UseAuthorization();
app.MapControllers();

app.Run();
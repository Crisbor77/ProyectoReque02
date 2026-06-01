using Microsoft.Data.SqlClient;
using Microsoft.Extensions.Configuration;

namespace Proyecto02RequeBackendAPI.Data.Conexiones
{
	public class ConexionAzure
	{
		private readonly string _connectionString;

		public ConexionAzure(IConfiguration configuration)
		{
			_connectionString = configuration.GetConnectionString("AzureSqlDatabase");
		}

		public SqlConnection ObtenerConexion()
		{
			return new SqlConnection(_connectionString);
		}
	}
}
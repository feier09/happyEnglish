using HappyEnglish.Core.Entities;
using HappyEnglish.Infrastructure.Services;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using SqlSugar;

namespace HappyEnglish.Infrastructure.Data;

public static class SqlSugarSetup
{
    public static IServiceCollection AddSqlSugar(this IServiceCollection services, IConfiguration configuration)
    {
        var connectionString = configuration.GetConnectionString("Default")
            ?? throw new InvalidOperationException("Connection string 'Default' not found.");

        services.AddSingleton<ISqlSugarClient>(_ =>
        {
            return new SqlSugarClient(new ConnectionConfig
            {
                ConnectionString = connectionString,
                DbType = DbType.MySql,
                IsAutoCloseConnection = true,
                InitKeyType = InitKeyType.Attribute,
                ConfigureExternalServices = new ConfigureExternalServices
                {
                    EntityService = (property, column) =>
                    {
                        if (column.IsPrimarykey)
                            column.IsNullable = false;
                    }
                }
            });
        });

        return services;
    }
}

public static class DbInitializer
{
    public static void Initialize(ISqlSugarClient db, bool createDatabase = true)
    {
        if (createDatabase)
        {
            StaticConfig.CodeFirst_MySqlCollate = "utf8mb4_general_ci";
            // 库不存在时自动创建（MySQL 支持；Oracle 等需手动建库）
            db.DbMaintenance.CreateDatabase();
        }

        db.CodeFirst.InitTables(typeof(User), typeof(Sentence), typeof(Favorite), typeof(Admin));
    }

    public static void SeedAdmin(ISqlSugarClient db, IConfiguration configuration)
    {
        AdminService.SeedDefaultAdmin(db, configuration);
    }
}

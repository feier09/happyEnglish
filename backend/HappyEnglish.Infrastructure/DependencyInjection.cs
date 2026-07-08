using HappyEnglish.Infrastructure.Auth;
using HappyEnglish.Infrastructure.Data;
using HappyEnglish.Infrastructure.Services;
using HappyEnglish.Infrastructure.Storage;
using Microsoft.Extensions.DependencyInjection;

namespace HappyEnglish.Infrastructure;

public static class DependencyInjection
{
    public static IServiceCollection AddInfrastructure(this IServiceCollection services)
    {
        services.AddSingleton<JwtTokenService>();
        services.AddSingleton<FileStorageService>();
        services.AddScoped<AuthService>();
        services.AddScoped<SentenceService>();
        services.AddScoped<AdminService>();
        services.AddScoped<FavoriteService>();
        services.AddScoped<UserManageService>();
        return services;
    }
}

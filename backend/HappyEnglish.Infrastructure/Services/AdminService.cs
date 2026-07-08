using HappyEnglish.Core.DTOs;
using HappyEnglish.Core.Entities;
using HappyEnglish.Infrastructure.Auth;
using Microsoft.Extensions.Configuration;
using SqlSugar;

namespace HappyEnglish.Infrastructure.Services;

public class AdminService
{
    private readonly ISqlSugarClient _db;
    private readonly JwtTokenService _jwtTokenService;

    public AdminService(ISqlSugarClient db, JwtTokenService jwtTokenService)
    {
        _db = db;
        _jwtTokenService = jwtTokenService;
    }

    public static void SeedDefaultAdmin(ISqlSugarClient db, IConfiguration configuration)
    {
        if (db.Queryable<Admin>().Any()) return;

        var username = configuration["Admin:Username"] ?? "admin";
        var password = configuration["Admin:Password"] ?? "admin123";

        db.Insertable(new Admin
        {
            Username = username,
            PasswordHash = BCrypt.Net.BCrypt.HashPassword(password),
            Nickname = "管理员",
            CreatedAt = DateTime.UtcNow,
            UpdatedAt = DateTime.UtcNow
        }).ExecuteCommand();
    }

    public async Task<(bool ok, string message, AdminLoginResponse? data)> LoginAsync(AdminLoginRequest request)
    {
        var admin = await _db.Queryable<Admin>().FirstAsync(a => a.Username == request.Username);
        if (admin is null || !BCrypt.Net.BCrypt.Verify(request.Password, admin.PasswordHash))
            return (false, "管理员账号或密码错误", null);

        var profile = ToProfile(admin);
        var token = _jwtTokenService.CreateAdminToken(admin.Id, admin.Username);
        return (true, "登录成功", new AdminLoginResponse(token, profile));
    }

    public async Task<AdminProfileDto?> GetProfileAsync(long adminId)
    {
        var admin = await _db.Queryable<Admin>().InSingleAsync(adminId);
        return admin is null ? null : ToProfile(admin);
    }

    public async Task<(bool ok, string message)> UpdateProfileAsync(long adminId, AdminUpdateProfileRequest request)
    {
        var admin = await _db.Queryable<Admin>().InSingleAsync(adminId);
        if (admin is null) return (false, "管理员不存在");

        if (!string.IsNullOrWhiteSpace(request.Nickname))
            admin.Nickname = request.Nickname.Trim();

        if (request.AvatarUrl is not null)
            admin.AvatarUrl = request.AvatarUrl;

        admin.UpdatedAt = DateTime.UtcNow;
        await _db.Updateable(admin).ExecuteCommandAsync();
        return (true, "资料已更新");
    }

    public async Task<(bool ok, string message)> ChangePasswordAsync(long adminId, AdminChangePasswordRequest request)
    {
        var admin = await _db.Queryable<Admin>().InSingleAsync(adminId);
        if (admin is null) return (false, "管理员不存在");

        if (!BCrypt.Net.BCrypt.Verify(request.OldPassword, admin.PasswordHash))
            return (false, "原密码错误");

        if (request.NewPassword.Length < 6)
            return (false, "新密码至少 6 位");

        admin.PasswordHash = BCrypt.Net.BCrypt.HashPassword(request.NewPassword);
        admin.UpdatedAt = DateTime.UtcNow;
        await _db.Updateable(admin).ExecuteCommandAsync();
        return (true, "密码修改成功");
    }

    private static AdminProfileDto ToProfile(Admin admin) =>
        new(admin.Id, admin.Username, admin.Nickname, admin.AvatarUrl);
}

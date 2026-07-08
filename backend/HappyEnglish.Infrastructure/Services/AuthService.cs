using HappyEnglish.Infrastructure.Auth;
using HappyEnglish.Core.DTOs;
using HappyEnglish.Core.Entities;
using SqlSugar;

namespace HappyEnglish.Infrastructure.Services;

public class AuthService
{
    private readonly ISqlSugarClient _db;
    private readonly JwtTokenService _jwtTokenService;

    public AuthService(ISqlSugarClient db, JwtTokenService jwtTokenService)
    {
        _db = db;
        _jwtTokenService = jwtTokenService;
    }

    public async Task<(bool ok, string message, LoginResponse? data)> RegisterAsync(RegisterRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Username) || string.IsNullOrWhiteSpace(request.Password))
            return (false, "用户名和密码不能为空", null);

        if (request.Password.Length < 6)
            return (false, "密码至少 6 位", null);

        var exists = await _db.Queryable<User>()
            .AnyAsync(u => u.Username == request.Username);

        if (exists)
            return (false, "用户名已存在", null);

        var user = new User
        {
            Username = request.Username.Trim(),
            PasswordHash = BCrypt.Net.BCrypt.HashPassword(request.Password),
            Nickname = string.IsNullOrWhiteSpace(request.Nickname) ? request.Username.Trim() : request.Nickname.Trim(),
            CreatedAt = DateTime.UtcNow
        };

        user.Id = await _db.Insertable(user).ExecuteReturnBigIdentityAsync();

        var profile = ToProfile(user);
        var token = _jwtTokenService.CreateUserToken(user.Id, user.Username);
        return (true, "注册成功", new LoginResponse(token, profile));
    }

    public async Task<(bool ok, string message, LoginResponse? data)> LoginAsync(LoginRequest request)
    {
        var user = await _db.Queryable<User>()
            .FirstAsync(u => u.Username == request.Username);

        if (user is null || !BCrypt.Net.BCrypt.Verify(request.Password, user.PasswordHash))
            return (false, "用户名或密码错误", null);

        if (!user.IsEnabled)
            return (false, "账号已被禁用，请联系管理员", null);

        var profile = ToProfile(user);
        var token = _jwtTokenService.CreateUserToken(user.Id, user.Username);
        return (true, "登录成功", new LoginResponse(token, profile));
    }

    public async Task<UserProfileDto?> GetProfileAsync(long userId)
    {
        var user = await _db.Queryable<User>().InSingleAsync(userId);
        return user is null ? null : ToProfile(user);
    }

    public async Task<(bool ok, string message)> UpdateProfileAsync(long userId, UpdateProfileRequest request)
    {
        var user = await _db.Queryable<User>().InSingleAsync(userId);
        if (user is null) return (false, "用户不存在");

        if (!string.IsNullOrWhiteSpace(request.Nickname))
            user.Nickname = request.Nickname.Trim();

        if (request.AvatarUrl is not null)
            user.AvatarUrl = request.AvatarUrl;

        await _db.Updateable(user).ExecuteCommandAsync();
        return (true, "更新成功");
    }

    public async Task<(bool ok, string message)> ChangePasswordAsync(long userId, ChangePasswordRequest request)
    {
        var user = await _db.Queryable<User>().InSingleAsync(userId);
        if (user is null) return (false, "用户不存在");

        if (!BCrypt.Net.BCrypt.Verify(request.OldPassword, user.PasswordHash))
            return (false, "原密码错误");

        user.PasswordHash = BCrypt.Net.BCrypt.HashPassword(request.NewPassword);
        await _db.Updateable(user).ExecuteCommandAsync();
        return (true, "密码修改成功");
    }

    private static UserProfileDto ToProfile(User user) =>
        new(user.Id, user.Username, user.Nickname, user.AvatarUrl);
}

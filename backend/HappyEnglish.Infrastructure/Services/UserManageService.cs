using HappyEnglish.Core.Constants;
using HappyEnglish.Core.DTOs;
using HappyEnglish.Core.Entities;
using SqlSugar;

namespace HappyEnglish.Infrastructure.Services;

public class UserManageService
{
    private readonly ISqlSugarClient _db;

    public UserManageService(ISqlSugarClient db)
    {
        _db = db;
    }

    public async Task<AdminUserListResult> GetListAsync(string? keyword, int page = 1, int pageSize = 20)
    {
        var query = _db.Queryable<User>().OrderByDescending(u => u.CreatedAt);
        if (!string.IsNullOrWhiteSpace(keyword))
            query = query.Where(u => u.Username.Contains(keyword) || (u.Nickname != null && u.Nickname.Contains(keyword)));

        var total = await query.CountAsync();
        var users = await query.ToPageListAsync(page, pageSize);
        var items = new List<AdminUserDto>();
        foreach (var user in users)
            items.Add(await MapAsync(user));

        return new AdminUserListResult(total, items);
    }

    public async Task<AdminUserDto?> GetByIdAsync(long id)
    {
        var user = await _db.Queryable<User>().InSingleAsync(id);
        return user is null ? null : await MapAsync(user);
    }

    public async Task<(bool ok, string message)> UpdateAsync(long id, AdminUpdateUserRequest request)
    {
        var user = await _db.Queryable<User>().InSingleAsync(id);
        if (user is null) return (false, "用户不存在");

        if (request.Nickname is not null)
            user.Nickname = string.IsNullOrWhiteSpace(request.Nickname) ? null : request.Nickname.Trim();

        if (request.IsEnabled.HasValue)
            user.IsEnabled = request.IsEnabled.Value;

        await _db.Updateable(user).ExecuteCommandAsync();
        return (true, "用户已更新");
    }

    public async Task<(bool ok, string message)> ResetPasswordAsync(long id, AdminResetUserPasswordRequest request)
    {
        if (request.NewPassword.Length < 6)
            return (false, "密码至少 6 位");

        var user = await _db.Queryable<User>().InSingleAsync(id);
        if (user is null) return (false, "用户不存在");

        user.PasswordHash = BCrypt.Net.BCrypt.HashPassword(request.NewPassword);
        await _db.Updateable(user).ExecuteCommandAsync();
        return (true, "密码已重置");
    }

    public async Task<(bool ok, string message)> DeleteAsync(long id)
    {
        var user = await _db.Queryable<User>().InSingleAsync(id);
        if (user is null) return (false, "用户不存在");

        var userSentenceIds = await _db.Queryable<Sentence>()
            .Where(s => s.UserId == id)
            .Select(s => s.Id)
            .ToListAsync();

        if (userSentenceIds.Count > 0)
        {
            await _db.Deleteable<Favorite>().Where(f => userSentenceIds.Contains(f.SentenceId)).ExecuteCommandAsync();
            await _db.Deleteable<Sentence>().Where(s => s.UserId == id).ExecuteCommandAsync();
        }

        await _db.Deleteable<Favorite>().Where(f => f.UserId == id).ExecuteCommandAsync();
        await _db.Deleteable<User>().In(id).ExecuteCommandAsync();
        return (true, "用户已删除");
    }

    private async Task<AdminUserDto> MapAsync(User user)
    {
        var favoriteCount = await _db.Queryable<Favorite>().Where(f => f.UserId == user.Id).CountAsync();
        var sentenceCount = await _db.Queryable<Sentence>()
            .Where(s => s.UserId == user.Id && s.SourceType == SourceTypes.User)
            .CountAsync();

        return new AdminUserDto(
            user.Id,
            user.Username,
            user.Nickname,
            user.AvatarUrl,
            user.IsEnabled,
            favoriteCount,
            sentenceCount,
            user.CreatedAt);
    }
}

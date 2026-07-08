namespace HappyEnglish.Core.DTOs;

public record AdminUserDto(
    long Id,
    string Username,
    string? Nickname,
    string? AvatarUrl,
    bool IsEnabled,
    int FavoriteCount,
    int SentenceCount,
    DateTime CreatedAt
);

public record AdminUpdateUserRequest(string? Nickname, bool? IsEnabled);

public record AdminResetUserPasswordRequest(string NewPassword);

public record AdminUserListResult(int Total, List<AdminUserDto> Items);

namespace HappyEnglish.Core.DTOs;

public record RegisterRequest(string Username, string Password, string? Nickname);

public record LoginRequest(string Username, string Password);

public record LoginResponse(string Token, UserProfileDto User);

public record UserProfileDto(long Id, string Username, string? Nickname, string? AvatarUrl);

public record UpdateProfileRequest(string? Nickname, string? AvatarUrl);

public record ChangePasswordRequest(string OldPassword, string NewPassword);

public record AdminLoginRequest(string Username, string Password);

public record AdminLoginResponse(string Token, AdminProfileDto Admin);

public record AdminProfileDto(long Id, string Username, string? Nickname, string? AvatarUrl);

public record AdminUpdateProfileRequest(string? Nickname, string? AvatarUrl);

public record AdminChangePasswordRequest(string OldPassword, string NewPassword);

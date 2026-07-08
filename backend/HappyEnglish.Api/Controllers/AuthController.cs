using HappyEnglish.Api.Extensions;
using HappyEnglish.Core.DTOs;
using HappyEnglish.Infrastructure.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace HappyEnglish.Api.Controllers;

[ApiController]
[Route("api/[controller]")]
public class AuthController : ControllerBase
{
    private readonly AuthService _authService;

    public AuthController(AuthService authService)
    {
        _authService = authService;
    }

    [HttpPost("register")]
    public async Task<ActionResult<ApiResult<LoginResponse>>> Register(RegisterRequest request)
    {
        var (ok, message, data) = await _authService.RegisterAsync(request);
        return ok ? Ok(ApiResult<LoginResponse>.Ok(data!, message)) : BadRequest(ApiResult<LoginResponse>.Fail(message));
    }

    [HttpPost("login")]
    public async Task<ActionResult<ApiResult<LoginResponse>>> Login(LoginRequest request)
    {
        var (ok, message, data) = await _authService.LoginAsync(request);
        return ok ? Ok(ApiResult<LoginResponse>.Ok(data!, message)) : BadRequest(ApiResult<LoginResponse>.Fail(message));
    }

    [Authorize]
    [HttpGet("profile")]
    public async Task<ActionResult<ApiResult<UserProfileDto>>> Profile()
    {
        var userId = User.GetUserId();
        var profile = await _authService.GetProfileAsync(userId);
        return profile is null
            ? NotFound(ApiResult<UserProfileDto>.Fail("用户不存在"))
            : Ok(ApiResult<UserProfileDto>.Ok(profile));
    }

    [Authorize]
    [HttpPut("profile")]
    public async Task<ActionResult<ApiResult>> UpdateProfile(UpdateProfileRequest request)
    {
        var (ok, message) = await _authService.UpdateProfileAsync(User.GetUserId(), request);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [Authorize]
    [HttpPut("password")]
    public async Task<ActionResult<ApiResult>> ChangePassword(ChangePasswordRequest request)
    {
        var (ok, message) = await _authService.ChangePasswordAsync(User.GetUserId(), request);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }
}

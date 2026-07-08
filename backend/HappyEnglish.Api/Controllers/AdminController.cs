using HappyEnglish.Api.Extensions;
using HappyEnglish.Core.DTOs;
using HappyEnglish.Infrastructure.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace HappyEnglish.Api.Controllers;

[ApiController]
[Route("api/admin")]
public class AdminController : ControllerBase
{
    private readonly SentenceService _sentenceService;
    private readonly AdminService _adminService;
    private readonly UserManageService _userManageService;

    public AdminController(
        SentenceService sentenceService,
        AdminService adminService,
        UserManageService userManageService)
    {
        _sentenceService = sentenceService;
        _adminService = adminService;
        _userManageService = userManageService;
    }

    [HttpPost("login")]
    public async Task<ActionResult<ApiResult<AdminLoginResponse>>> Login(AdminLoginRequest request)
    {
        var (ok, message, data) = await _adminService.LoginAsync(request);
        return ok
            ? Ok(ApiResult<AdminLoginResponse>.Ok(data!, message))
            : BadRequest(ApiResult<AdminLoginResponse>.Fail(message));
    }

    [Authorize(Roles = "admin")]
    [HttpGet("me")]
    public async Task<ActionResult<ApiResult<AdminProfileDto>>> Me()
    {
        var profile = await _adminService.GetProfileAsync(User.GetAdminId());
        return profile is null
            ? NotFound(ApiResult<AdminProfileDto>.Fail("管理员不存在"))
            : Ok(ApiResult<AdminProfileDto>.Ok(profile));
    }

    [Authorize(Roles = "admin")]
    [HttpPut("profile")]
    public async Task<ActionResult<ApiResult>> UpdateProfile(AdminUpdateProfileRequest request)
    {
        var (ok, message) = await _adminService.UpdateProfileAsync(User.GetAdminId(), request);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [Authorize(Roles = "admin")]
    [HttpPut("password")]
    public async Task<ActionResult<ApiResult>> ChangePassword(AdminChangePasswordRequest request)
    {
        var (ok, message) = await _adminService.ChangePasswordAsync(User.GetAdminId(), request);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [Authorize(Roles = "admin")]
    [HttpGet("sentences")]
    public async Task<ActionResult<ApiResult<List<SentenceDto>>>> List()
    {
        var data = await _sentenceService.GetAllOfficialAsync();
        return Ok(ApiResult<List<SentenceDto>>.Ok(data));
    }

    [Authorize(Roles = "admin")]
    [HttpPost("sentences")]
    [RequestSizeLimit(10 * 1024 * 1024)]
    public async Task<ActionResult<ApiResult<SentenceDto>>> Create([FromForm] AdminCreateSentenceRequest request, IFormFile audio)
    {
        try
        {
            var (ok, message, data) = await _sentenceService.CreateOfficialAsync(request, audio);
            return ok
                ? Ok(ApiResult<SentenceDto>.Ok(data!, message))
                : BadRequest(ApiResult<SentenceDto>.Fail(message));
        }
        catch (Exception ex)
        {
            return BadRequest(ApiResult<SentenceDto>.Fail(ex.Message));
        }
    }

    [Authorize(Roles = "admin")]
    [HttpPut("sentences/{id:long}")]
    public async Task<ActionResult<ApiResult>> Update(long id, AdminUpdateSentenceRequest request)
    {
        var (ok, message) = await _sentenceService.UpdateOfficialAsync(id, request);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [Authorize(Roles = "admin")]
    [HttpDelete("sentences/{id:long}")]
    public async Task<ActionResult<ApiResult>> Delete(long id)
    {
        var (ok, message) = await _sentenceService.DeleteOfficialAsync(id);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [Authorize(Roles = "admin")]
    [HttpGet("users")]
    public async Task<ActionResult<ApiResult<AdminUserListResult>>> ListUsers(
        [FromQuery] string? keyword,
        [FromQuery] int page = 1,
        [FromQuery] int pageSize = 20)
    {
        var data = await _userManageService.GetListAsync(keyword, page, pageSize);
        return Ok(ApiResult<AdminUserListResult>.Ok(data));
    }

    [Authorize(Roles = "admin")]
    [HttpGet("users/{id:long}")]
    public async Task<ActionResult<ApiResult<AdminUserDto>>> GetUser(long id)
    {
        var user = await _userManageService.GetByIdAsync(id);
        return user is null
            ? NotFound(ApiResult<AdminUserDto>.Fail("用户不存在"))
            : Ok(ApiResult<AdminUserDto>.Ok(user));
    }

    [Authorize(Roles = "admin")]
    [HttpPut("users/{id:long}")]
    public async Task<ActionResult<ApiResult>> UpdateUser(long id, AdminUpdateUserRequest request)
    {
        var (ok, message) = await _userManageService.UpdateAsync(id, request);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [Authorize(Roles = "admin")]
    [HttpPut("users/{id:long}/password")]
    public async Task<ActionResult<ApiResult>> ResetUserPassword(long id, AdminResetUserPasswordRequest request)
    {
        var (ok, message) = await _userManageService.ResetPasswordAsync(id, request);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [Authorize(Roles = "admin")]
    [HttpDelete("users/{id:long}")]
    public async Task<ActionResult<ApiResult>> DeleteUser(long id)
    {
        var (ok, message) = await _userManageService.DeleteAsync(id);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }
}

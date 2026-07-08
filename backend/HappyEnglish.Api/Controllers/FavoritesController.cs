using HappyEnglish.Api.Extensions;
using HappyEnglish.Core.DTOs;
using HappyEnglish.Infrastructure.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace HappyEnglish.Api.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class FavoritesController : ControllerBase
{
    private readonly FavoriteService _favoriteService;

    public FavoritesController(FavoriteService favoriteService)
    {
        _favoriteService = favoriteService;
    }

    [HttpGet]
    public async Task<ActionResult<ApiResult<List<SentenceDto>>>> List([FromQuery] string? q)
    {
        var data = await _favoriteService.GetMyFavoritesAsync(User.GetUserId(), q);
        return Ok(ApiResult<List<SentenceDto>>.Ok(data));
    }

    [HttpGet("random")]
    public async Task<ActionResult<ApiResult<SentenceDto>>> Random()
    {
        var data = await _favoriteService.GetRandomAsync(User.GetUserId());
        return data is null
            ? NotFound(ApiResult<SentenceDto>.Fail("收藏为空，先去收藏一些句子吧"))
            : Ok(ApiResult<SentenceDto>.Ok(data));
    }

    [HttpPost("{sentenceId:long}")]
    public async Task<ActionResult<ApiResult>> Add(long sentenceId)
    {
        var (ok, message) = await _favoriteService.AddAsync(User.GetUserId(), sentenceId);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }

    [HttpDelete("{sentenceId:long}")]
    public async Task<ActionResult<ApiResult>> Remove(long sentenceId)
    {
        var (ok, message) = await _favoriteService.RemoveAsync(User.GetUserId(), sentenceId);
        return ok ? Ok(ApiResult.Ok(message)) : BadRequest(ApiResult.Fail(message));
    }
}

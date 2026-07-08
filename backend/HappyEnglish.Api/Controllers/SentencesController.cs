using HappyEnglish.Api.Extensions;
using HappyEnglish.Core.DTOs;
using HappyEnglish.Infrastructure.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace HappyEnglish.Api.Controllers;

[ApiController]
[Route("api/[controller]")]
public class SentencesController : ControllerBase
{
    private readonly SentenceService _sentenceService;

    public SentencesController(SentenceService sentenceService)
    {
        _sentenceService = sentenceService;
    }

    [HttpGet("hot")]
    public async Task<ActionResult<ApiResult<List<SentenceDto>>>> Hot([FromQuery] int count = 10)
    {
        long? userId = User.Identity?.IsAuthenticated == true ? User.GetUserId() : null;
        var data = await _sentenceService.GetHotAsync(userId, count);
        return Ok(ApiResult<List<SentenceDto>>.Ok(data));
    }

    [HttpGet("plaza")]
    public async Task<ActionResult<ApiResult<List<SentenceDto>>>> Plaza([FromQuery] int page = 1, [FromQuery] int pageSize = 20)
    {
        long? userId = User.Identity?.IsAuthenticated == true ? User.GetUserId() : null;
        var data = await _sentenceService.GetPlazaAsync(userId, page, pageSize);
        return Ok(ApiResult<List<SentenceDto>>.Ok(data));
    }

    [HttpGet("search")]
    public async Task<ActionResult<ApiResult<List<SentenceDto>>>> Search([FromQuery] string q, [FromQuery] int page = 1, [FromQuery] int pageSize = 20)
    {
        if (string.IsNullOrWhiteSpace(q))
            return BadRequest(ApiResult<List<SentenceDto>>.Fail("搜索关键词不能为空"));

        long? userId = User.Identity?.IsAuthenticated == true ? User.GetUserId() : null;
        var data = await _sentenceService.SearchAsync(q, userId, page, pageSize);
        return Ok(ApiResult<List<SentenceDto>>.Ok(data));
    }

    [HttpGet("{id:long}")]
    public async Task<ActionResult<ApiResult<SentenceDto>>> Get(long id)
    {
        long? userId = User.Identity?.IsAuthenticated == true ? User.GetUserId() : null;
        var data = await _sentenceService.GetByIdAsync(id, userId);
        return data is null
            ? NotFound(ApiResult<SentenceDto>.Fail("句子不存在"))
            : Ok(ApiResult<SentenceDto>.Ok(data));
    }

    [Authorize]
    [HttpPost]
    [RequestSizeLimit(10 * 1024 * 1024)]
    public async Task<ActionResult<ApiResult<SentenceDto>>> Create([FromForm] CreateSentenceRequest request, IFormFile audio)
    {
        try
        {
            var (ok, message, data) = await _sentenceService.CreateUserSentenceAsync(User.GetUserId(), request, audio);
            return ok
                ? Ok(ApiResult<SentenceDto>.Ok(data!, message))
                : BadRequest(ApiResult<SentenceDto>.Fail(message));
        }
        catch (Exception ex)
        {
            return BadRequest(ApiResult<SentenceDto>.Fail(ex.Message));
        }
    }
}

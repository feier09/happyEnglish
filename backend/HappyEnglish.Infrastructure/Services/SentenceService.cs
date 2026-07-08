using HappyEnglish.Core.Constants;
using HappyEnglish.Core.DTOs;
using HappyEnglish.Core.Entities;
using HappyEnglish.Infrastructure.Storage;
using Microsoft.AspNetCore.Http;
using SqlSugar;

namespace HappyEnglish.Infrastructure.Services;

public class SentenceService
{
    private readonly ISqlSugarClient _db;
    private readonly FileStorageService _fileStorage;

    public SentenceService(ISqlSugarClient db, FileStorageService fileStorage)
    {
        _db = db;
        _fileStorage = fileStorage;
    }

    public async Task<List<SentenceDto>> GetPlazaAsync(long? userId, int page = 1, int pageSize = 20)
    {
        var sentences = await _db.Queryable<Sentence>()
            .Where(s => s.SourceType == SourceTypes.Official && s.Status == SentenceStatuses.Approved)
            .OrderByDescending(s => s.FavoriteCount)
            .OrderByDescending(s => s.CreatedAt)
            .ToPageListAsync(page, pageSize);

        return await MapListAsync(sentences, userId);
    }

    public async Task<List<SentenceDto>> GetHotAsync(long? userId, int count = 10)
    {
        var sentences = await _db.Queryable<Sentence>()
            .Where(s => s.SourceType == SourceTypes.Official && s.Status == SentenceStatuses.Approved)
            .OrderByDescending(s => s.FavoriteCount)
            .Take(count)
            .ToListAsync();

        return await MapListAsync(sentences, userId);
    }

    public async Task<List<SentenceDto>> SearchAsync(string keyword, long? userId, int page = 1, int pageSize = 20)
    {
        var sentences = await _db.Queryable<Sentence>()
            .Where(s => s.ChineseText.Contains(keyword))
            .Where(s => s.Status == SentenceStatuses.Approved)
            .Where(s => s.SourceType == SourceTypes.Official ||
                        (s.SourceType == SourceTypes.User && s.UserId == userId))
            .OrderByDescending(s => s.CreatedAt)
            .ToPageListAsync(page, pageSize);

        return await MapListAsync(sentences, userId);
    }

    public async Task<SentenceDto?> GetByIdAsync(long id, long? userId)
    {
        var sentence = await _db.Queryable<Sentence>().InSingleAsync(id);
        if (sentence is null) return null;
        return await MapAsync(sentence, userId);
    }

    public async Task<(bool ok, string message, SentenceDto? data)> CreateUserSentenceAsync(
        long userId, CreateSentenceRequest request, IFormFile audioFile)
    {
        if (string.IsNullOrWhiteSpace(request.ChineseText))
            return (false, "中文句子不能为空", null);

        var audioUrl = await _fileStorage.SaveAudioAsync(audioFile);

        var sentence = new Sentence
        {
            UserId = userId,
            ChineseText = request.ChineseText.Trim(),
            EnglishText = string.IsNullOrWhiteSpace(request.EnglishText) ? null : request.EnglishText.Trim(),
            AudioUrl = audioUrl,
            SourceType = SourceTypes.User,
            Status = SentenceStatuses.Approved,
            CreatedAt = DateTime.UtcNow
        };

        sentence.Id = await _db.Insertable(sentence).ExecuteReturnBigIdentityAsync();

        await _db.Insertable(new Favorite
        {
            UserId = userId,
            SentenceId = sentence.Id,
            CreatedAt = DateTime.UtcNow
        }).ExecuteCommandAsync();

        return (true, "上传成功", await MapAsync(sentence, userId));
    }

    public async Task<(bool ok, string message, SentenceDto? data)> CreateOfficialAsync(
        AdminCreateSentenceRequest request, IFormFile audioFile)
    {
        if (string.IsNullOrWhiteSpace(request.ChineseText))
            return (false, "中文句子不能为空", null);

        var audioUrl = await _fileStorage.SaveAudioAsync(audioFile);

        var sentence = new Sentence
        {
            ChineseText = request.ChineseText.Trim(),
            EnglishText = string.IsNullOrWhiteSpace(request.EnglishText) ? null : request.EnglishText.Trim(),
            AudioUrl = audioUrl,
            SourceType = SourceTypes.Official,
            Status = SentenceStatuses.Approved,
            CreatedAt = DateTime.UtcNow
        };

        sentence.Id = await _db.Insertable(sentence).ExecuteReturnBigIdentityAsync();
        return (true, "创建成功", await MapAsync(sentence, null));
    }

    public async Task<(bool ok, string message)> UpdateOfficialAsync(long id, AdminUpdateSentenceRequest request)
    {
        var sentence = await _db.Queryable<Sentence>().InSingleAsync(id);
        if (sentence is null || sentence.SourceType != SourceTypes.Official)
            return (false, "官方句子不存在");

        sentence.ChineseText = request.ChineseText.Trim();
        sentence.EnglishText = string.IsNullOrWhiteSpace(request.EnglishText) ? null : request.EnglishText.Trim();
        sentence.Status = request.Status;

        await _db.Updateable(sentence).ExecuteCommandAsync();
        return (true, "更新成功");
    }

    public async Task<(bool ok, string message)> DeleteOfficialAsync(long id)
    {
        var sentence = await _db.Queryable<Sentence>().InSingleAsync(id);
        if (sentence is null || sentence.SourceType != SourceTypes.Official)
            return (false, "官方句子不存在");

        await _db.Deleteable<Favorite>().Where(f => f.SentenceId == id).ExecuteCommandAsync();
        await _db.Deleteable<Sentence>().In(id).ExecuteCommandAsync();
        return (true, "删除成功");
    }

    public async Task<List<SentenceDto>> GetAllOfficialAsync()
    {
        var sentences = await _db.Queryable<Sentence>()
            .Where(s => s.SourceType == SourceTypes.Official)
            .OrderByDescending(s => s.FavoriteCount)
            .ToListAsync();

        return await MapListAsync(sentences, null);
    }

    private async Task<List<SentenceDto>> MapListAsync(List<Sentence> sentences, long? userId)
    {
        var result = new List<SentenceDto>();
        foreach (var sentence in sentences)
            result.Add(await MapAsync(sentence, userId));
        return result;
    }

    private async Task<SentenceDto> MapAsync(Sentence sentence, long? userId)
    {
        var isFavorited = false;
        if (userId.HasValue)
        {
            isFavorited = await _db.Queryable<Favorite>()
                .AnyAsync(f => f.UserId == userId.Value && f.SentenceId == sentence.Id);
        }

        return new SentenceDto(
            sentence.Id,
            sentence.ChineseText,
            sentence.EnglishText,
            sentence.AudioUrl,
            sentence.SourceType,
            sentence.FavoriteCount,
            isFavorited,
            sentence.Status,
            sentence.CreatedAt);
    }
}

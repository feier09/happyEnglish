using HappyEnglish.Core.DTOs;
using HappyEnglish.Core.Entities;
using SqlSugar;

namespace HappyEnglish.Infrastructure.Services;

public class FavoriteService
{
    private readonly ISqlSugarClient _db;
    private readonly SentenceService _sentenceService;

    public FavoriteService(ISqlSugarClient db, SentenceService sentenceService)
    {
        _db = db;
        _sentenceService = sentenceService;
    }

    public async Task<List<SentenceDto>> GetMyFavoritesAsync(long userId, string? keyword = null)
    {
        var query = _db.Queryable<Favorite, Sentence>((f, s) => f.SentenceId == s.Id)
            .Where((f, s) => f.UserId == userId)
            .OrderByDescending((f, s) => f.CreatedAt);

        if (!string.IsNullOrWhiteSpace(keyword))
            query = query.Where((f, s) => s.ChineseText.Contains(keyword));

        var sentences = await query.Select((f, s) => s).ToListAsync();
        var result = new List<SentenceDto>();
        foreach (var sentence in sentences)
            result.Add(await _sentenceService.GetByIdAsync(sentence.Id, userId) ?? throw new InvalidOperationException());
        return result;
    }

    public async Task<(bool ok, string message)> AddAsync(long userId, long sentenceId)
    {
        var sentence = await _db.Queryable<Sentence>().InSingleAsync(sentenceId);
        if (sentence is null) return (false, "句子不存在");

        var exists = await _db.Queryable<Favorite>()
            .AnyAsync(f => f.UserId == userId && f.SentenceId == sentenceId);

        if (exists) return (false, "已收藏");

        await _db.Insertable(new Favorite
        {
            UserId = userId,
            SentenceId = sentenceId,
            CreatedAt = DateTime.UtcNow
        }).ExecuteCommandAsync();

        await _db.Updateable<Sentence>()
            .SetColumns(s => s.FavoriteCount == s.FavoriteCount + 1)
            .Where(s => s.Id == sentenceId)
            .ExecuteCommandAsync();

        return (true, "收藏成功");
    }

    public async Task<(bool ok, string message)> RemoveAsync(long userId, long sentenceId)
    {
        var deleted = await _db.Deleteable<Favorite>()
            .Where(f => f.UserId == userId && f.SentenceId == sentenceId)
            .ExecuteCommandAsync();

        if (deleted == 0) return (false, "未收藏该句子");

        await _db.Updateable<Sentence>()
            .SetColumns(s => s.FavoriteCount == SqlFunc.IIF(s.FavoriteCount > 0, s.FavoriteCount - 1, 0))
            .Where(s => s.Id == sentenceId)
            .ExecuteCommandAsync();

        return (true, "已取消收藏");
    }

    public async Task<SentenceDto?> GetRandomAsync(long userId)
    {
        var sentenceIds = await _db.Queryable<Favorite>()
            .Where(f => f.UserId == userId)
            .Select(f => f.SentenceId)
            .ToListAsync();

        if (sentenceIds.Count == 0) return null;

        var randomId = sentenceIds[Random.Shared.Next(sentenceIds.Count)];
        return await _sentenceService.GetByIdAsync(randomId, userId);
    }
}

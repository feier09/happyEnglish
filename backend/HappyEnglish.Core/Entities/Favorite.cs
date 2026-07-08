using SqlSugar;

namespace HappyEnglish.Core.Entities;

[SugarTable("favorites")]
public class Favorite
{
    [SugarColumn(IsPrimaryKey = true, IsIdentity = true)]
    public long Id { get; set; }

    public long UserId { get; set; }

    public long SentenceId { get; set; }

    public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
}

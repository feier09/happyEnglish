using SqlSugar;

namespace HappyEnglish.Core.Entities;

[SugarTable("sentences")]
public class Sentence
{
    [SugarColumn(IsPrimaryKey = true, IsIdentity = true)]
    public long Id { get; set; }

    [SugarColumn(IsNullable = true)]
    public long? UserId { get; set; }

    [SugarColumn(Length = 500, IsNullable = false)]
    public string ChineseText { get; set; } = string.Empty;

    [SugarColumn(Length = 500, IsNullable = true)]
    public string? EnglishText { get; set; }

    [SugarColumn(Length = 500, IsNullable = false)]
    public string AudioUrl { get; set; } = string.Empty;

    [SugarColumn(Length = 500, IsNullable = true)]
    public string? VideoUrl { get; set; }

    [SugarColumn(Length = 20, IsNullable = false)]
    public string SourceType { get; set; } = "user";

    public int FavoriteCount { get; set; }

    [SugarColumn(Length = 20, IsNullable = false)]
    public string Status { get; set; } = "approved";

    public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
}

namespace HappyEnglish.Core.DTOs;

public record SentenceDto(
    long Id,
    string ChineseText,
    string? EnglishText,
    string AudioUrl,
    string SourceType,
    int FavoriteCount,
    bool IsFavorited,
    string Status,
    DateTime CreatedAt
);

public record CreateSentenceRequest(string ChineseText, string? EnglishText);

public record AdminCreateSentenceRequest(string ChineseText, string? EnglishText);

public record AdminUpdateSentenceRequest(string ChineseText, string? EnglishText, string Status);

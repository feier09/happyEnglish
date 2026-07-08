using Microsoft.AspNetCore.Http;
using Microsoft.Extensions.Configuration;

namespace HappyEnglish.Infrastructure.Storage;

public class FileStorageService
{
    private readonly string _rootPath;
    private readonly long _maxAudioBytes;

    private static readonly HashSet<string> AllowedExtensions = new(StringComparer.OrdinalIgnoreCase)
    {
        ".mp3", ".m4a", ".wav", ".aac"
    };

    public FileStorageService(IConfiguration configuration)
    {
        _rootPath = configuration["FileStorage:RootPath"] ?? "uploads";
        _maxAudioBytes = long.TryParse(configuration["FileStorage:MaxAudioBytes"], out var size)
            ? size
            : 10 * 1024 * 1024;
    }

    public async Task<string> SaveAudioAsync(IFormFile file, CancellationToken cancellationToken = default)
    {
        if (file.Length <= 0)
            throw new InvalidOperationException("音频文件不能为空");

        if (file.Length > _maxAudioBytes)
            throw new InvalidOperationException("音频文件不能超过 10MB");

        var extension = Path.GetExtension(file.FileName);
        if (!AllowedExtensions.Contains(extension))
            throw new InvalidOperationException("仅支持 mp3/m4a/wav/aac 格式");

        var folder = Path.Combine(_rootPath, "audio", DateTime.UtcNow.ToString("yyyyMM"));
        Directory.CreateDirectory(folder);

        var fileName = $"{Guid.NewGuid():N}{extension}";
        var fullPath = Path.Combine(folder, fileName);

        await using var stream = File.Create(fullPath);
        await file.CopyToAsync(stream, cancellationToken);

        return $"/uploads/audio/{DateTime.UtcNow:yyyyMM}/{fileName}";
    }
}

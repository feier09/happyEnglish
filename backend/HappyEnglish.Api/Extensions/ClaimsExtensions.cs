using System.Security.Claims;

namespace HappyEnglish.Api.Extensions;

public static class ClaimsExtensions
{
    public static long GetUserId(this ClaimsPrincipal user)
    {
        var id = user.FindFirstValue(ClaimTypes.NameIdentifier);
        return long.Parse(id ?? throw new UnauthorizedAccessException());
    }

    public static long GetAdminId(this ClaimsPrincipal user) => user.GetUserId();
}

# 🛡️ Content Filtering - Hentai Removal

## Overview
The app now **automatically filters out all hentai and adult content** from MangaDex searches and results.

## How It Works

### 1. Content Rating Filter
- **Only allows**: `safe` and `suggestive` content
- **Blocks**: `erotica` and `pornographic` content ratings

### 2. Tag-Based Filtering
Automatically excludes manga with these tags:
- Hentai
- Erotica
- Sexual Content
- Pornographic
- Explicit Sexual Content
- Adult Content
- Sexual Violence
- Guro
- Lolicon
- Shotacon

### 3. Multi-Layer Protection

#### Layer 1: API Request Filtering
```kotlin
contentRating = listOf("safe", "suggestive") // Only safe content
excludedTags = hentaiTagIds // Exclude hentai tags
```

#### Layer 2: Response Filtering
After receiving results, the app double-checks:
- Filters out any manga with `erotica` or `pornographic` content rating
- Removes manga with hentai-related tags

#### Layer 3: Manga Detail Check
When loading manga details:
- Checks content rating
- Checks tags
- Rejects if hentai/erotic content detected

#### Layer 4: Chapter Access Check
Before loading chapters:
- Verifies manga is safe
- Blocks access if manga is hentai

## Implementation Details

### Cached Tag IDs
- Hentai tag IDs are cached after first fetch
- Avoids repeated API calls
- Improves performance

### Search Function
```kotlin
searchMangaDex(
    title = "Manga Title",
    contentRating = listOf("safe", "suggestive"), // Forced safe
    excludedTags = hentaiTagIds // Auto-excluded
)
```

### Manga Detail Function
```kotlin
getMangaDexById(id) // Checks and rejects hentai
```

### Chapter Loading Function
```kotlin
getMangaDexChapters(mangaId) // Verifies manga is safe first
```

## User Experience

✅ **Users will only see:**
- Safe content (general audience)
- Suggestive content (mild themes)

❌ **Users will NEVER see:**
- Hentai
- Erotica
- Pornographic content
- Explicit sexual content

## Error Handling

If a user somehow tries to access hentai content:
- Returns error: "This content is not available"
- Error code: 403 (Forbidden)
- Logs the attempt with X-Request-ID

## Performance

- Tag IDs are cached after first fetch
- Filtering happens at multiple levels for safety
- No performance impact on normal searches

## Testing

To verify filtering works:
1. Search for any manga
2. All results should be safe/suggestive only
3. Try accessing a hentai manga directly (if you know the ID)
4. Should be blocked with error message

## Notes

- Filtering is **automatic** - no user settings needed
- Works for all MangaDex searches
- Applies to both search and direct manga access
- Cannot be bypassed by users


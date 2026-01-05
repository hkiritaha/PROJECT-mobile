# 📖 How MangaDex Chapter Reading Works

## Overview
Your app now uses **TWO APIs** together:
- **Jikan API** → Search & Info (title, cover, genres, ratings)
- **MangaDex API** → Chapters & Reading (actual manga pages)

## 🔄 Complete Reading Flow

### Step 1: User Views Manga Detail (Jikan API)
```
User clicks manga → DetailScreen shows:
- Title, cover, synopsis, genres, stats
- **"📖 Read Manga" button** (NEW!)
```

### Step 2: User Clicks "Read Manga" Button
```
Button clicked → App searches MangaDex:
1. Takes manga title from Jikan
2. Searches MangaDex API: GET /manga?title="Manga Title"
3. Gets first matching manga ID
4. Navigates to ChaptersListScreen
```

### Step 3: Chapters List Screen
```
ChaptersListScreen shows:
- All available chapters for this manga
- Chapter number, title, language, page count
- "Read" button on each chapter
```

### Step 4: User Clicks a Chapter
```
Chapter clicked → ChapterReaderScreen:
1. Gets chapter ID
2. Calls: GET /at-home/server/{chapterId}
3. Receives: baseUrl + hash + page filenames
4. Displays pages one by one
```

### Step 5: Reading Pages
```
Each page URL format:
{baseUrl}/data/{hash}/{pageFilename}

Example:
https://uploads.mangadex.org/data/abc123/page-001.jpg
```

## 🛡️ Error Handling (MangaDex Security Guidelines)

### X-Request-ID Logging
Every MangaDex API response includes `X-Request-ID` header. On errors (status ≥ 400):

```kotlin
Log.e(TAG, """
    Request ID: ${response.header("X-Request-ID")}
    Status: ${response.code}
    URL: ${request.url}
    
    Request:
    ${requestBody}
    
    Response:
    ${responseBody}
""")
```

This helps MangaDex support debug issues when you report bugs.

## 📁 Code Structure

### Files Created/Modified:

1. **MangaDexModels.kt** - Data models for MangaDex API
2. **MangaDexApiService.kt** - API endpoints interface
3. **NetworkModule.kt** - Enhanced with MangaDex error interceptor
4. **MangaRepository.kt** - Added MangaDex methods
5. **MangaViewModel.kt** - Added chapter reading states
6. **ChaptersListScreen.kt** - Shows all chapters
7. **ChapterReaderScreen.kt** - Displays chapter pages
8. **DetailScreen.kt** - Added "Read Manga" button
9. **MainActivity.kt** - Added navigation routes

## 🎯 Key Functions

### Search MangaDex by Title
```kotlin
viewModel.searchMangaDexForReading("One Piece") { mangaDexId ->
    if (mangaDexId != null) {
        // Navigate to chapters
    }
}
```

### Load Chapters
```kotlin
viewModel.loadMangaDexChapters(mangaDexId)
// Returns: List<MangaDexChapter>
```

### Load Chapter Pages
```kotlin
viewModel.loadChapterPages(chapterId)
// Returns: MangaDexChapterPages with:
// - baseUrl
// - hash
// - data (list of page filenames)
```

### Build Page URL
```kotlin
val pageUrl = "$baseUrl/data/$hash/$pageFilename"
```

## 🔍 Tag Filtering (Bonus Feature)

You can also search with included/excluded tags:

```kotlin
viewModel.searchMangaDex(
    title = "Action Manga",
    includedTagNames = listOf("Action", "Romance"),
    excludedTagNames = listOf("Harem")
)
```

The app converts tag names to UUIDs automatically using `/manga/tag` endpoint.

## ✅ What Works Now

1. ✅ **"Read Manga" button** on every manga detail page
2. ✅ **Automatic MangaDex search** by title
3. ✅ **Chapters list** with all available chapters
4. ✅ **Chapter reader** with page-by-page display
5. ✅ **Proper error handling** with X-Request-ID logging
6. ✅ **Navigation flow**: Detail → Chapters → Reader

## 🚀 User Experience

1. User browses manga (Jikan API)
2. Clicks manga → sees details
3. Clicks **"📖 Read Manga"** button
4. App searches MangaDex automatically
5. Shows chapters list
6. Clicks chapter → reads manga!

## 🐛 Troubleshooting

**If "Read Manga" doesn't find manga:**
- Manga might not be on MangaDex
- Title might not match exactly
- Try searching manually on MangaDex website

**If chapters don't load:**
- Check internet connection
- Check Logcat for X-Request-ID error logs
- Verify manga ID is correct

**If pages don't display:**
- Check if chapter has pages
- Verify baseUrl and hash are correct
- Check image URLs in Logcat

## 📝 Notes

- MangaDex API is free and doesn't require authentication
- Rate limiting: Be respectful, don't spam requests
- Error logs include X-Request-ID for MangaDex support
- All chapter pages are loaded from MangaDex CDN


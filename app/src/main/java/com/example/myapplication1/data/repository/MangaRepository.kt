package com.example.myapplication1.data.repository

import com.example.myapplication1.data.api.GenreInfo
import com.example.myapplication1.data.api.JikanApiService
import com.example.myapplication1.data.api.MangaDexApiService
import com.example.myapplication1.data.api.MangaRecommendation
import com.example.myapplication1.data.model.*
import com.example.myapplication1.data.network.ApiResult
import com.example.myapplication1.data.network.NetworkModule
import com.example.myapplication1.data.network.safeApiCall

/**
 * Manga Repository - Single source of truth for manga data
 * Uses Jikan API for search/info and MangaDex API for chapters/reading
 */
class MangaRepository {
    
    private val jikanApiService: JikanApiService = NetworkModule.createJikanService()
    private val mangadexApiService: MangaDexApiService = NetworkModule.createMangaDexService()
    
    /**
     * Get top manga list
     */
    suspend fun getTopManga(
        page: Int = 1,
        limit: Int = 25,
        filter: String? = null
    ): ApiResult<Pair<List<Manga>, Pagination?>> {
        return when (val result = safeApiCall { jikanApiService.getTopManga(page, limit, filter) }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = Pair(result.data.data, result.data.pagination),
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Search manga
     */
    suspend fun searchManga(
        query: String,
        page: Int = 1,
        limit: Int = 25,
        type: String? = null,
        status: String? = null,
        orderBy: String? = null,
        sort: String? = null,
        genres: String? = null
    ): ApiResult<Pair<List<Manga>, Pagination?>> {
        return when (val result = safeApiCall { 
            jikanApiService.searchManga(query, page, limit, type, status, orderBy, sort, genres) 
        }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = Pair(result.data.data, result.data.pagination),
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get manga details by ID
     */
    suspend fun getMangaById(id: Int): ApiResult<Manga> {
        return when (val result = safeApiCall { jikanApiService.getMangaById(id) }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = result.data.data,
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get manga characters
     */
    suspend fun getMangaCharacters(id: Int): ApiResult<List<CharacterEntry>> {
        return when (val result = safeApiCall { jikanApiService.getMangaCharacters(id) }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = result.data.data,
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get manga recommendations
     */
    suspend fun getMangaRecommendations(id: Int): ApiResult<List<MangaRecommendation>> {
        return when (val result = safeApiCall { jikanApiService.getMangaRecommendations(id) }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = result.data.data,
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get random manga
     */
    suspend fun getRandomManga(): ApiResult<Manga> {
        return when (val result = safeApiCall { jikanApiService.getRandomManga() }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = result.data.data,
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get manga by genre
     */
    suspend fun getMangaByGenre(
        genreIds: String,
        page: Int = 1,
        limit: Int = 25
    ): ApiResult<Pair<List<Manga>, Pagination?>> {
        return when (val result = safeApiCall { 
            jikanApiService.getMangaByGenre(genreIds, page, limit) 
        }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = Pair(result.data.data, result.data.pagination),
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get all manga genres
     */
    suspend fun getMangaGenres(): ApiResult<List<GenreInfo>> {
        return when (val result = safeApiCall { jikanApiService.getMangaGenres() }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = result.data.data,
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    // ========== MangaDex API Methods ==========
    
    // Cache for hentai tag IDs to avoid repeated API calls
    private var cachedHentaiTagIds: List<String>? = null
    
    /**
     * Get hentai/erotic tag IDs to exclude
     * Common hentai-related tag names in MangaDex
     * Uses cache to avoid repeated API calls
     */
    private suspend fun getHentaiTagIds(): List<String> {
        // Return cached if available
        cachedHentaiTagIds?.let { return it }
        
        val hentaiTagNames = listOf(
            "Hentai",
            "Erotica",
            "Sexual Content",
            "Pornographic",
            "Explicit Sexual Content",
            "Adult Content",
            "Sexual Violence",
            "Guro",
            "Lolicon",
            "Shotacon"
        )
        
        val tagIds = when (val tagsResult = getMangaDexTags()) {
            is ApiResult.Success -> {
                tagsResult.data
                    .filter { tag -> 
                        val tagName = tag.getName().lowercase()
                        hentaiTagNames.any { hentaiName -> 
                            tagName.contains(hentaiName.lowercase()) 
                        }
                    }
                    .map { it.id }
            }
            else -> emptyList()
        }
        
        // Cache the result
        cachedHentaiTagIds = tagIds
        return tagIds
    }
    
    /**
     * Search manga on MangaDex by title
     * ALWAYS excludes hentai/erotic content
     */
    suspend fun searchMangaDex(
        title: String? = null,
        limit: Int = 20,
        offset: Int = 0,
        includedTagIds: List<String>? = null,
        excludedTagIds: List<String>? = null,
        contentRating: List<String>? = listOf("safe", "suggestive") // Only safe content
    ): ApiResult<Pair<List<MangaDexManga>, Int?>> {
        // Always exclude hentai tags
        val hentaiTagIds = getHentaiTagIds()
        val allExcludedTags = (excludedTagIds ?: emptyList()) + hentaiTagIds
        
        return when (val result = safeApiCall { 
            mangadexApiService.searchManga(
                title = title,
                limit = limit,
                offset = offset,
                includedTags = includedTagIds,
                excludedTags = allExcludedTags.distinct(), // Remove duplicates
                contentRating = contentRating ?: listOf("safe", "suggestive") // Force safe content only
            ) 
        }) {
            is ApiResult.Success -> {
                // Double-check: Filter out any manga with explicit content rating
                val filteredData = result.data.data.filter { manga ->
                    manga.attributes.contentRating?.lowercase() !in listOf("erotica", "pornographic")
                }
                ApiResult.Success(
                    data = Pair(filteredData, result.data.total),
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get manga details from MangaDex
     * Filters out hentai/erotic content
     */
    suspend fun getMangaDexById(id: String): ApiResult<MangaDexManga> {
        return when (val result = safeApiCall { 
            mangadexApiService.getMangaById(id) 
        }) {
            is ApiResult.Success -> {
                val manga = result.data.data
                // Check if manga is hentai/erotic - reject if so
                val isHentai = manga.attributes.contentRating?.lowercase() in listOf("erotica", "pornographic") ||
                               manga.attributes.tags?.any { tag ->
                                   val tagName = tag.getName().lowercase()
                                   tagName.contains("hentai") || tagName.contains("erotica") || 
                                   tagName.contains("sexual content") || tagName.contains("pornographic")
                               } == true
                
                if (isHentai) {
                    ApiResult.Error(
                        code = 403,
                        message = "This content is not available",
                        requestId = result.requestId
                    )
                } else {
                    ApiResult.Success(
                        data = manga,
                        requestId = result.requestId
                    )
                }
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get manga chapters from MangaDex
     * Only returns chapters if manga is not hentai/erotic
     */
    suspend fun getMangaDexChapters(
        mangaId: String,
        limit: Int = 100,
        offset: Int = 0,
        language: List<String> = listOf("en")
    ): ApiResult<Pair<List<MangaDexChapter>, Int?>> {
        // First check if manga is safe
        val mangaResult = getMangaDexById(mangaId)
        if (mangaResult is ApiResult.Error) {
            return mangaResult
        }
        
        return when (val result = safeApiCall { 
            mangadexApiService.getMangaChapters(mangaId, limit, offset, language) 
        }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = Pair(result.data.data, result.data.total),
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get chapter pages from MangaDex
     */
    suspend fun getChapterPages(chapterId: String): ApiResult<MangaDexChapterPages> {
        return when (val result = safeApiCall { 
            mangadexApiService.getChapterPages(chapterId) 
        }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = result.data,
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get all MangaDex tags
     */
    suspend fun getMangaDexTags(): ApiResult<List<MangaDexTag>> {
        return when (val result = safeApiCall { 
            mangadexApiService.getTags() 
        }) {
            is ApiResult.Success -> {
                ApiResult.Success(
                    data = result.data.data,
                    requestId = result.requestId
                )
            }
            is ApiResult.Error -> result
            is ApiResult.Loading -> result
        }
    }
    
    /**
     * Get tag IDs by names (for filtering)
     */
    suspend fun getTagIdsByNames(
        includedNames: List<String>,
        excludedNames: List<String>
    ): ApiResult<Pair<List<String>, List<String>>> {
        return when (val tagsResult = getMangaDexTags()) {
            is ApiResult.Success -> {
                val tags = tagsResult.data
                val includedIds = tags
                    .filter { tag -> includedNames.any { name -> 
                        tag.getName().equals(name, ignoreCase = true) 
                    }}
                    .map { it.id }
                val excludedIds = tags
                    .filter { tag -> excludedNames.any { name -> 
                        tag.getName().equals(name, ignoreCase = true) 
                    }}
                    .map { it.id }
                ApiResult.Success(
                    data = Pair(includedIds, excludedIds),
                    requestId = tagsResult.requestId
                )
            }
            is ApiResult.Error -> tagsResult
            is ApiResult.Loading -> tagsResult
        }
    }
    
    companion object {
        @Volatile
        private var instance: MangaRepository? = null
        
        fun getInstance(): MangaRepository {
            return instance ?: synchronized(this) {
                instance ?: MangaRepository().also { instance = it }
            }
        }
    }
}


package com.heronikostudios.vaultbrowse

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.util.UUID

data class FavouritesImportResult(
    val addedCount: Int,
    val updatedCount: Int,
    val skippedCount: Int,
    val totalCount: Int
)

data class FavouritePlatformCount(
    val platformKey: String,
    val platformName: String,
    val count: Int
)

class FavouritesManager(private val prefs: SharedPreferences) {

    constructor(context: Context) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private val favourites = mutableListOf<Favourite>()
    private val listeners = mutableListOf<() -> Unit>()

    init {
        loadFavourites()
    }

    companion object {
        private const val PREFS_NAME = "vault_browse_favourites"
        private const val KEY_FAVOURITES = "saved_favourites_v1"
        const val EXPORT_FORMAT_VERSION = 1

        fun normalizeUrl(url: String): String {
            val polished = UrlPolisher.polishUrl(url).polishedUrl.trim()
            return polished.trimEnd('/')
        }

        fun platformKeyFor(favourite: Favourite): String {
            return favourite.platformId.ifBlank { favourite.platformName.ifBlank { "web" } }.lowercase()
        }

        fun filterFavourites(
            items: List<Favourite>,
            query: String = "",
            platformFilterKey: String? = null
        ): List<Favourite> {
            val cleanQuery = query.trim()
            val cleanPlatformKey = platformFilterKey?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }

            if (cleanQuery.isEmpty() && cleanPlatformKey == null) {
                return items
            }

            return items.filter { fav ->
                val matchesPlatform = cleanPlatformKey == null || platformKeyFor(fav) == cleanPlatformKey
                val matchesQuery = cleanQuery.isEmpty() ||
                    fav.title.contains(cleanQuery, ignoreCase = true) ||
                    fav.url.contains(cleanQuery, ignoreCase = true) ||
                    fav.platformName.contains(cleanQuery, ignoreCase = true)
                matchesPlatform && matchesQuery
            }
        }
    }

    private fun loadFavourites() {
        favourites.clear()
        val jsonStr = prefs.getString(KEY_FAVOURITES, null) ?: return
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                favourites.add(Favourite.fromJson(obj))
            }
        } catch (_: Exception) {}
    }

    private fun saveFavourites() {
        val array = JSONArray()
        for (f in favourites) {
            array.put(f.toJson())
        }
        prefs.edit { putString(KEY_FAVOURITES, array.toString()) }
        notifyChanged()
    }

    fun getAllFavourites(): List<Favourite> {
        return favourites.toList()
    }

    fun getFavouritesCount(): Int = favourites.size

    fun getDistinctPlatforms(): List<FavouritePlatformCount> {
        val counts = linkedMapOf<String, Pair<String, Int>>()
        for (fav in favourites) {
            val key = platformKeyFor(fav)
            val label = fav.platformName.ifBlank { fav.platformId.ifBlank { "Web" } }
            val existing = counts[key]
            if (existing == null) {
                counts[key] = label to 1
            } else {
                counts[key] = existing.first to (existing.second + 1)
            }
        }
        return counts.entries
            .map { (key, pair) -> FavouritePlatformCount(key, pair.first, pair.second) }
            .sortedByDescending { it.count }
    }

    fun isFavourite(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val normalized = normalizeUrl(url)
        return favourites.any { normalizeUrl(it.url) == normalized }
    }

    fun getFavouriteForUrl(url: String?): Favourite? {
        if (url.isNullOrBlank()) return null
        val normalized = normalizeUrl(url)
        return favourites.firstOrNull { normalizeUrl(it.url) == normalized }
    }

    fun addFavourite(title: String, url: String, platform: Platform): Favourite {
        val cleanUrl = UrlPolisher.polishUrl(url).polishedUrl.trim()
        val cleanTitle = if (title.isNotBlank()) title.trim() else platform.name

        val existingIndex = favourites.indexOfFirst { normalizeUrl(it.url) == normalizeUrl(cleanUrl) }
        val item = if (existingIndex >= 0) {
            val updated = favourites[existingIndex].copy(
                title = cleanTitle,
                url = cleanUrl,
                platformId = platform.id,
                platformName = platform.name
            )
            favourites[existingIndex] = updated
            updated
        } else {
            val fav = Favourite(
                title = cleanTitle,
                url = cleanUrl,
                platformId = platform.id,
                platformName = platform.name
            )
            favourites.add(0, fav)
            fav
        }
        saveFavourites()
        return item
    }

    fun removeFavourite(id: String): Boolean {
        val removed = favourites.removeAll { it.id == id }
        if (removed) {
            saveFavourites()
        }
        return removed
    }

    fun removeFavouriteByUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val normalized = normalizeUrl(url)
        val removed = favourites.removeAll { normalizeUrl(it.url) == normalized }
        if (removed) {
            saveFavourites()
        }
        return removed
    }

    fun updateTitle(id: String, newTitle: String): Boolean {
        val index = favourites.indexOfFirst { it.id == id }
        if (index >= 0) {
            favourites[index] = favourites[index].copy(title = newTitle.trim())
            saveFavourites()
            return true
        }
        return false
    }

    fun clearAll() {
        favourites.clear()
        saveFavourites()
    }

    fun exportToJson(): String {
        val array = JSONArray()
        for (fav in favourites) {
            array.put(fav.toJson())
        }
        val root = JSONObject().apply {
            put("app", "VaultBrowse")
            put("version", EXPORT_FORMAT_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("favourites", array)
        }
        return root.toString(2)
    }

    fun importFromJson(
        jsonString: String,
        replaceExisting: Boolean = false
    ): Result<FavouritesImportResult> {
        val trimmed = jsonString.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty backup file"))
        }

        val itemsArray: JSONArray = try {
            when (val parsed = JSONTokener(trimmed).nextValue()) {
                is JSONObject -> parsed.optJSONArray("favourites")
                    ?: return Result.failure(IllegalArgumentException("Missing favourites array"))
                is JSONArray -> parsed
                else -> return Result.failure(IllegalArgumentException("Invalid JSON backup format"))
            }
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val parsedItems = mutableListOf<Favourite>()
        var skippedCount = 0

        for (i in 0 until itemsArray.length()) {
            val obj = itemsArray.optJSONObject(i)
            if (obj == null) {
                skippedCount++
                continue
            }
            val rawUrl = obj.optString("url", "").trim()
            if (!rawUrl.startsWith("http://", ignoreCase = true) &&
                !rawUrl.startsWith("https://", ignoreCase = true)
            ) {
                skippedCount++
                continue
            }
            val cleanUrl = UrlPolisher.polishUrl(rawUrl).polishedUrl.trim()
            val rawId = obj.optString("id", "").trim()
            val rawPlatformId = obj.optString("platformId", "").trim()
            val rawPlatformName = obj.optString("platformName", "").trim()
            val hostFallback = Platform.extractHost(cleanUrl)?.removePrefix("www.") ?: "Web"
            val resolvedPlatformName = rawPlatformName.ifBlank { hostFallback }
            val rawTitle = obj.optString("title", "").trim()
            val resolvedTitle = rawTitle.ifBlank { resolvedPlatformName }
            val createdAt = obj.optLong("createdAt", 0L).let {
                if (it > 0L) it else System.currentTimeMillis()
            }

            parsedItems.add(
                Favourite(
                    id = rawId.ifBlank { UUID.randomUUID().toString() },
                    title = resolvedTitle,
                    url = cleanUrl,
                    platformId = rawPlatformId,
                    platformName = resolvedPlatformName,
                    createdAt = createdAt
                )
            )
        }

        var addedCount = 0
        var updatedCount = 0

        if (replaceExisting) {
            favourites.clear()
            val seenUrls = hashSetOf<String>()
            for (item in parsedItems) {
                val key = normalizeUrl(item.url)
                if (seenUrls.add(key)) {
                    favourites.add(item)
                    addedCount++
                } else {
                    skippedCount++
                }
            }
        } else {
            val existingByUrl = favourites.withIndex().associateBy(
                { normalizeUrl(it.value.url) },
                { it.index }
            ).toMutableMap()
            val toPrepend = mutableListOf<Favourite>()

            for (item in parsedItems) {
                val key = normalizeUrl(item.url)
                val existingIdx = existingByUrl[key]
                if (existingIdx != null) {
                    val existing = favourites[existingIdx]
                    if (existing.title != item.title && item.title.isNotBlank()) {
                        favourites[existingIdx] = existing.copy(
                            title = item.title,
                            platformId = item.platformId.ifBlank { existing.platformId },
                            platformName = item.platformName.ifBlank { existing.platformName }
                        )
                        updatedCount++
                    } else {
                        skippedCount++
                    }
                } else {
                    existingByUrl[key] = -1 // mark seen
                    toPrepend.add(item)
                    addedCount++
                }
            }
            if (toPrepend.isNotEmpty()) {
                favourites.addAll(0, toPrepend)
            }
        }

        saveFavourites()
        return Result.success(
            FavouritesImportResult(
                addedCount = addedCount,
                updatedCount = updatedCount,
                skippedCount = skippedCount,
                totalCount = favourites.size
            )
        )
    }

    fun addChangeListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun removeChangeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyChanged() {
        for (l in listeners) {
            l.invoke()
        }
    }
}

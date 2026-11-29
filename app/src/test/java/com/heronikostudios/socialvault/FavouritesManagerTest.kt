package com.heronikostudios.socialvault

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FavouritesManagerTest {

    private lateinit var fakePrefs: FakeSharedPreferences
    private lateinit var manager: FavouritesManager

    private val platformX = Platform(
        id = "x",
        name = "X",
        url = "https://x.com",
        iconType = "x",
        allowedDomains = listOf("x.com", "twitter.com")
    )

    private val platformInsta = Platform(
        id = "instagram",
        name = "Instagram",
        url = "https://www.instagram.com",
        iconType = "instagram",
        allowedDomains = listOf("instagram.com")
    )

    @Before
    fun setUp() {
        fakePrefs = FakeSharedPreferences()
        manager = FavouritesManager(fakePrefs)
    }

    @Test
    fun testFavouriteSerializationAndDeserialization() {
        val original = Favourite(
            id = "fav-123",
            title = "Test Post",
            url = "https://x.com/user/status/123456",
            platformId = "x",
            platformName = "X",
            createdAt = 1700000000000L
        )

        val json = original.toJson()
        val restored = Favourite.fromJson(json)

        assertEquals(original.id, restored.id)
        assertEquals(original.title, restored.title)
        assertEquals(original.url, restored.url)
        assertEquals(original.platformId, restored.platformId)
        assertEquals(original.platformName, restored.platformName)
        assertEquals(original.createdAt, restored.createdAt)
    }

    @Test
    fun testNormalizeUrl_stripsTrackingAndTrailingSlash() {
        val urlWithTracking = "https://x.com/user/status/123456?s=20&t=abcxyz/"
        val normalized = FavouritesManager.normalizeUrl(urlWithTracking)
        assertEquals("https://x.com/user/status/123456", normalized)

        val igUrl = "https://www.instagram.com/reel/C7abc123/?igsh=MWZ4d3J2bnEx"
        val normalizedIg = FavouritesManager.normalizeUrl(igUrl)
        assertEquals("https://www.instagram.com/reel/C7abc123", normalizedIg)
    }

    @Test
    fun testAddFavourite_cleansTrackingAndSaves() {
        val dirtyUrl = "https://x.com/tech_insider/status/987654?s=46&t=Tracker123"
        val fav = manager.addFavourite(
            title = "Interesting Tweet",
            url = dirtyUrl,
            platform = platformX
        )

        // URL must be stripped of tracking parameters
        assertEquals("https://x.com/tech_insider/status/987654", fav.url)
        assertEquals("Interesting Tweet", fav.title)
        assertEquals(1, manager.getFavouritesCount())

        // isFavourite must match both dirty and clean URL variants
        assertTrue(manager.isFavourite(dirtyUrl))
        assertTrue(manager.isFavourite("https://x.com/tech_insider/status/987654"))
        assertTrue(manager.isFavourite("https://x.com/tech_insider/status/987654/"))

        val found = manager.getFavouriteForUrl(dirtyUrl)
        assertNotNull(found)
        assertEquals(fav.id, found?.id)
    }

    @Test
    fun testAddFavourite_updatesExistingInsteadOfDuplicating() {
        val url = "https://www.instagram.com/p/C-photo123"
        manager.addFavourite("Old Title", url, platformInsta)
        assertEquals(1, manager.getFavouritesCount())

        // Add again with tracking param and updated title
        manager.addFavourite("New Title", "$url?igsh=xyz987", platformInsta)
        assertEquals(1, manager.getFavouritesCount())

        val list = manager.getAllFavourites()
        assertEquals(1, list.size)
        assertEquals("New Title", list[0].title)
    }

    @Test
    fun testRemoveFavourite_byIdAndByUrl() {
        val fav1 = manager.addFavourite("Post 1", "https://x.com/p/1", platformX)
        val fav2 = manager.addFavourite("Post 2", "https://x.com/p/2", platformX)
        assertEquals(2, manager.getFavouritesCount())

        // Remove by ID
        val removed1 = manager.removeFavourite(fav1.id)
        assertTrue(removed1)
        assertEquals(1, manager.getFavouritesCount())
        assertFalse(manager.isFavourite(fav1.url))

        // Remove by URL (even with tracking query parameter)
        val removed2 = manager.removeFavouriteByUrl("${fav2.url}?s=20")
        assertTrue(removed2)
        assertEquals(0, manager.getFavouritesCount())
        assertFalse(manager.isFavourite(fav2.url))
    }

    @Test
    fun testUpdateTitle_changesStoredTitle() {
        val fav = manager.addFavourite("Original Title", "https://x.com/post/99", platformX)
        val success = manager.updateTitle(fav.id, "Renamed Title")
        assertTrue(success)

        val updated = manager.getFavouriteForUrl(fav.url)
        assertEquals("Renamed Title", updated?.title)

        val failed = manager.updateTitle("non_existent_id", "New Title")
        assertFalse(failed)
    }

    @Test
    fun testClearAll_removesEverything() {
        manager.addFavourite("1", "https://x.com/1", platformX)
        manager.addFavourite("2", "https://x.com/2", platformX)
        manager.addFavourite("3", "https://x.com/3", platformX)
        assertEquals(3, manager.getFavouritesCount())

        manager.clearAll()
        assertEquals(0, manager.getFavouritesCount())
        assertTrue(manager.getAllFavourites().isEmpty())
    }

    @Test
    fun testPersistence_survivesReloadFromPreferences() {
        manager.addFavourite("Persisted Post", "https://x.com/persisted/1?s=20", platformX)
        assertEquals(1, manager.getFavouritesCount())

        // Simulate app relaunch by creating a new manager with the same preferences
        val newManager = FavouritesManager(fakePrefs)
        assertEquals(1, newManager.getFavouritesCount())
        val item = newManager.getAllFavourites()[0]
        assertEquals("Persisted Post", item.title)
        assertEquals("https://x.com/persisted/1", item.url)
    }

    @Test
    fun testChangeListener_calledOnModifications() {
        var callCount = 0
        val listener: () -> Unit = { callCount++ }
        manager.addChangeListener(listener)

        val fav = manager.addFavourite("Title", "https://x.com/test", platformX)
        assertEquals(1, callCount)

        manager.updateTitle(fav.id, "Updated")
        assertEquals(2, callCount)

        manager.removeFavourite(fav.id)
        assertEquals(3, callCount)

        manager.removeChangeListener(listener)
        manager.addFavourite("Title 2", "https://x.com/test2", platformX)
        assertEquals(3, callCount)
    }

    @Test
    fun testExportAndImport_wrappedAndRawArrayFormats() {
        manager.addFavourite("Post A", "https://x.com/user/1?s=20", platformX)
        manager.addFavourite("Reel B", "https://www.instagram.com/reel/abc/?igsh=123", platformInsta)

        val exportedJson = manager.exportToJson()
        assertTrue(exportedJson.contains("\"app\": \"SocialVault\""))
        assertTrue(exportedJson.contains("\"version\": 1"))

        val targetPrefs = FakeSharedPreferences()
        val targetManager = FavouritesManager(targetPrefs)
        val result = targetManager.importFromJson(exportedJson, replaceExisting = false)

        assertTrue(result.isSuccess)
        val summary = result.getOrThrow()
        assertEquals(2, summary.addedCount)
        assertEquals(0, summary.updatedCount)
        assertEquals(0, summary.skippedCount)
        assertEquals(2, summary.totalCount)
        assertTrue(targetManager.isFavourite("https://x.com/user/1"))
        assertTrue(targetManager.isFavourite("https://www.instagram.com/reel/abc"))

        // Raw array format support
        val rawArrayJson = """[{"title":"Item Z","url":"https://www.amazon.it/dp/B001?tag=abc","platformId":"amazon","platformName":"Amazon"}]"""
        val rawResult = targetManager.importFromJson(rawArrayJson, replaceExisting = false)
        assertTrue(rawResult.isSuccess)
        assertEquals(1, rawResult.getOrThrow().addedCount)
        assertEquals(3, targetManager.getFavouritesCount())
        assertTrue(targetManager.isFavourite("https://www.amazon.it/dp/B001"))
    }

    @Test
    fun testImport_mergeUpdatesChangedTitlesAndRejectsUnsafeSchemes() {
        manager.addFavourite("Old Title", "https://x.com/post/1", platformX)

        val backupJson = """
            {
              "version": 1,
              "favourites": [
                {"title": "Updated Title", "url": "https://x.com/post/1?s=46", "platformId": "x", "platformName": "X"},
                {"title": "XSS Attempt", "url": "javascript:alert(1)", "platformId": "x", "platformName": "X"},
                {"title": "Local File", "url": "file:///etc/passwd", "platformId": "x", "platformName": "X"},
                {"title": "Valid New", "url": "https://www.instagram.com/p/xyz", "platformId": "instagram", "platformName": "Instagram"}
              ]
            }
        """.trimIndent()

        val res = manager.importFromJson(backupJson, replaceExisting = false)
        assertTrue(res.isSuccess)
        val summary = res.getOrThrow()
        assertEquals(1, summary.addedCount)
        assertEquals(1, summary.updatedCount)
        assertEquals(2, summary.skippedCount)
        assertEquals(2, summary.totalCount)
        assertEquals("Updated Title", manager.getFavouriteForUrl("https://x.com/post/1")?.title)
    }

    @Test
    fun testImport_replaceModeReplacesExistingAndDeduplicates() {
        manager.addFavourite("Existing One", "https://x.com/old", platformX)

        val backupJson = """
            [
              {"title": "First", "url": "https://www.instagram.com/p/1", "platformId": "instagram", "platformName": "Instagram"},
              {"title": "Duplicate", "url": "https://www.instagram.com/p/1/?igsh=99", "platformId": "instagram", "platformName": "Instagram"}
            ]
        """.trimIndent()

        val res = manager.importFromJson(backupJson, replaceExisting = true)
        assertTrue(res.isSuccess)
        val summary = res.getOrThrow()
        assertEquals(1, summary.addedCount)
        assertEquals(1, summary.skippedCount)
        assertEquals(1, summary.totalCount)
        assertFalse(manager.isFavourite("https://x.com/old"))
    }

    @Test
    fun testImport_invalidJsonReturnsFailure() {
        assertTrue(manager.importFromJson("not valid json").isFailure)
        assertTrue(manager.importFromJson("   ").isFailure)
        assertTrue(manager.importFromJson("""{"version":1}""").isFailure)
    }

    @Test
    fun testFilterFavourites_byQueryAndPlatform() {
        val amazon = Platform(id = "amazon", name = "Amazon", url = "https://www.amazon.com", category = PlatformCategory.SHOPPING)
        manager.addFavourite("Kotlin Coroutines Guide", "https://x.com/dev/1", platformX)
        manager.addFavourite("Espresso Machine", "https://www.amazon.it/dp/B123", amazon)
        manager.addFavourite("Coffee Grinder", "https://www.amazon.it/dp/B456", amazon)

        val all = manager.getAllFavourites()
        assertEquals(3, FavouritesManager.filterFavourites(all, "", null).size)

        val queryOnly = FavouritesManager.filterFavourites(all, "coffee", null)
        assertEquals(1, queryOnly.size)
        assertEquals("Coffee Grinder", queryOnly[0].title)

        val platformOnly = FavouritesManager.filterFavourites(all, "", "amazon")
        assertEquals(2, platformOnly.size)

        val combined = FavouritesManager.filterFavourites(all, "B123", "amazon")
        assertEquals(1, combined.size)
        assertEquals("Espresso Machine", combined[0].title)

        val distinct = manager.getDistinctPlatforms()
        assertEquals(2, distinct.size)
        assertEquals("amazon", distinct[0].platformKey)
        assertEquals(2, distinct[0].count)
    }

    private class FakeSharedPreferences : SharedPreferences, SharedPreferences.Editor {
        private val data = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data.toMutableMap()
        override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            @Suppress("UNCHECKED_CAST") (data[key] as? MutableSet<String>) ?: defValues
        override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun edit(): SharedPreferences.Editor = this
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        override fun putString(key: String?, value: String?): SharedPreferences.Editor { data[key ?: ""] = value; return this }
        override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor { data[key ?: ""] = values; return this }
        override fun putInt(key: String?, value: Int): SharedPreferences.Editor { data[key ?: ""] = value; return this }
        override fun putLong(key: String?, value: Long): SharedPreferences.Editor { data[key ?: ""] = value; return this }
        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor { data[key ?: ""] = value; return this }
        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor { data[key ?: ""] = value; return this }
        override fun remove(key: String?): SharedPreferences.Editor { data.remove(key); return this }
        override fun clear(): SharedPreferences.Editor { data.clear(); return this }
        override fun commit(): Boolean = true
        override fun apply() {}
    }
}

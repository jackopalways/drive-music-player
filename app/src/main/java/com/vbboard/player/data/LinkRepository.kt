package com.vbboard.player.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

class LinkRepository(private val context: Context) {

    private val client = OkHttpClient()
    private val prefs = context.getSharedPreferences("vibeboard", Context.MODE_PRIVATE)

    /**
     * Resolves a pasted link (or several links in one string) into playable tracks.
     * Supports individual files and public folders.
     */
    suspend fun resolve(input: String): List<DriveTrack> = withContext(Dispatchers.IO) {
        val parts = input.split(Regex("[\\s,]+")).filter { it.isNotBlank() }
        val result = mutableListOf<DriveTrack>()
        val seen = HashSet<String>()

        for (part in parts) {
            val id = DriveLink.extractId(part) ?: continue
            val tracks = if (DriveLink.isFolder(part)) fetchFolder(id) else listOf(single(id))
            for (t in tracks) {
                if (seen.add(t.id)) result.add(t)
            }
        }
        result
    }

    private fun single(id: String) =
        DriveTrack(id = id, name = "Drive audio ${id.takeLast(6)}", mimeType = "", size = 0L)

    private fun fetchFolder(folderId: String): List<DriveTrack> {
        val url = "https://drive.google.com/embeddedfolderview?id=$folderId#list"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android) VibeBoard")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val html = response.body?.string() ?: return emptyList()

                val ids = Regex("id=\"entry-([A-Za-z0-9_-]+)\"")
                    .findAll(html)
                    .map { it.groupValues[1] }
                    .toList()
                val titles = Regex("<div class=\"flip-entry-title\">([^<]*)</div>")
                    .findAll(html)
                    .map { it.groupValues[1] }
                    .toList()

                ids.mapIndexed { index, id ->
                    val rawName = titles.getOrNull(index)?.trim().orEmpty()
                    val name = if (rawName.isNotEmpty()) rawName else "Drive audio ${id.takeLast(6)}"
                    DriveTrack(id = id, name = name, mimeType = "", size = 0L)
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun loadSaved(): List<DriveTrack> {
        val raw = prefs.getString(KEY_TRACKS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val out = ArrayList<DriveTrack>(array.length())
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                out.add(
                    DriveTrack(
                        id = o.getString("id"),
                        name = o.optString("name", "Drive audio"),
                        mimeType = o.optString("mimeType", ""),
                        size = o.optLong("size", 0L),
                        needsAuth = o.optBoolean("needsAuth", false)
                    )
                )
            }
            out
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(tracks: List<DriveTrack>) {
        val array = JSONArray()
        for (t in tracks) {
            array.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("mimeType", t.mimeType)
                    put("size", t.size)
                }
            )
        }
        prefs.edit().putString(KEY_TRACKS, array.toString()).apply()
    }

    private companion object {
        const val KEY_TRACKS = "tracks"
    }
}

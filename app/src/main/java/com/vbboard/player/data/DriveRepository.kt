package com.vbboard.player.data

import android.content.Context
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.api.signin.GoogleSignIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

/**
 * Talks to the Google Drive REST API v3.
 * Auth uses the access token obtained from the Google Sign-In session
 * (drive.readonly scope requested at sign-in time).
 */
class DriveRepository(private val context: Context) {

    private val client = OkHttpClient()

    private val driveScope = "oauth2:https://www.googleapis.com/auth/drive.readonly"

    suspend fun getAccessToken(): String? = withContext(Dispatchers.IO) {
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return@withContext null
        val acct = account.account ?: return@withContext null
        try {
            GoogleAuthUtil.getToken(context, acct, driveScope)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun listAudio(): List<DriveTrack> = withContext(Dispatchers.IO) {
        val token = getAccessToken() ?: return@withContext emptyList()

        val query = "trashed = false and (" +
            "mimeType contains 'audio' or " +
            "name contains '.mp3' or name contains '.m4a' or " +
            "name contains '.aac' or name contains '.wav' or " +
            "name contains '.flac' or name contains '.ogg')"

        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://www.googleapis.com/drive/v3/files" +
            "?pageSize=200&fields=files(id,name,mimeType,size)&q=$encoded"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string() ?: return@withContext emptyList()
                val files = JSONObject(body).optJSONArray("files") ?: return@withContext emptyList()
                val result = ArrayList<DriveTrack>(files.length())
                for (i in 0 until files.length()) {
                    val o = files.getJSONObject(i)
                    result.add(
                        DriveTrack(
                            id = o.getString("id"),
                            name = o.optString("name", "Unknown"),
                            mimeType = o.optString("mimeType", ""),
                            size = o.optString("size", "0").toLongOrNull() ?: 0L
                        )
                    )
                }
                result
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun streamUrl(id: String): String =
        "https://www.googleapis.com/drive/v3/files/$id?alt=media"
}

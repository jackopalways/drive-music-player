package com.vbboard.player.data

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.GoogleAuthException
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder

/** Outcome of a Drive request, so callers can show the real reason instead of an empty list. */
sealed class DriveResult {
    data class Success(val tracks: List<DriveTrack>) : DriveResult()
    data class NeedsPermission(val message: String) : DriveResult()
    data class Failed(val message: String) : DriveResult()
}

/**
 * Lists audio files from the signed-in user's Google Drive using the
 * drive.readonly scope obtained from Google Sign-In.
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
            Log.w(TAG, "getToken failed: ${e.javaClass.simpleName}: ${e.message}")
            null
        }
    }

    suspend fun listAudio(): DriveResult = withContext(Dispatchers.IO) {
        val account = GoogleSignIn.getLastSignedInAccount(context)
            ?: return@withContext DriveResult.NeedsPermission(
                "Not signed in to Google yet. Tap \u201cSign in with Google\u201d first."
            )
        val acct = account.account
            ?: return@withContext DriveResult.Failed(
                "This device has no usable Google account."
            )

        val token = try {
            GoogleAuthUtil.getToken(context, acct, driveScope)
        } catch (e: UserRecoverableAuthException) {
            Log.w(TAG, "recoverable auth: ${e.message}")
            return@withContext DriveResult.NeedsPermission(
                "Google still needs your consent for Drive access. " +
                    "Tap \u201cSign in with Google\u201d again and approve Drive."
            )
        } catch (e: GoogleAuthException) {
            Log.e(TAG, "GoogleAuthException", e)
            return@withContext DriveResult.Failed(
                "Google refused Drive access: ${e.message ?: e.javaClass.simpleName}. " +
                    "Check that the Drive API is enabled for this app's OAuth project " +
                    "and that the account is a test user."
            )
        } catch (e: IOException) {
            Log.e(TAG, "network error getting token", e)
            return@withContext DriveResult.Failed(
                "Network error while getting Drive access: ${e.message}"
            )
        } catch (e: Exception) {
            Log.e(TAG, "getToken failed", e)
            return@withContext DriveResult.Failed(
                "Could not get Drive access token: ${e.javaClass.simpleName}: ${e.message}"
            )
        }

        fetchTracks(token)
    }

    private fun fetchTracks(token: String): DriveResult {
        val query = "trashed = false and (" +
            "mimeType contains 'audio' or " +
            "name contains '.mp3' or name contains '.m4a' or " +
            "name contains '.aac' or name contains '.wav' or " +
            "name contains '.flac' or name contains '.ogg' or " +
            "name contains '.opus')"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://www.googleapis.com/drive/v3/files" +
            "?pageSize=200&fields=files(id,name,mimeType,size)&q=$encoded"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val detail = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull()?.takeIf { it.isNotBlank() }
                        ?: body.take(300).ifBlank { response.message }
                    Log.e(TAG, "Drive API ${response.code}: $detail")
                    DriveResult.Failed("Drive API error ${response.code}: $detail")
                } else {
                    val files = JSONObject(body).optJSONArray("files")
                    if (files == null) {
                        DriveResult.Success(emptyList())
                    } else {
                        val result = ArrayList<DriveTrack>(files.length())
                        for (i in 0 until files.length()) {
                            val o = files.getJSONObject(i)
                            result.add(
                                DriveTrack(
                                    id = o.getString("id"),
                                    name = o.optString("name", "Unknown"),
                                    mimeType = o.optString("mimeType", ""),
                                    size = o.optString("size", "0").toLongOrNull() ?: 0L,
                                    needsAuth = true
                                )
                            )
                        }
                        DriveResult.Success(result)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "listAudio failed", e)
            DriveResult.Failed("Could not read Drive: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private companion object {
        const val TAG = "DriveRepo"
    }
}

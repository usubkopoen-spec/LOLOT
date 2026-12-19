package com.sontoloyo.lolot.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Repository lokal: semua data disimpan di perangkat (SharedPreferences + folder files/videos).
 * Tidak butuh server, jadi gratis dan cocok untuk pengujian.
 */
class LolotRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("lolot_prefs", Context.MODE_PRIVATE)
    private val videoDir = File(appContext.filesDir, "videos").apply { mkdirs() }

    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppState> = _state.asStateFlow()

    // ---------- Aksi ----------

    fun toggleLike(videoId: String) = update { s ->
        val liked = if (videoId in s.likedIds) s.likedIds - videoId else s.likedIds + videoId
        s.copy(likedIds = liked)
    }

    fun toggleFollow(username: String) = update { s ->
        if (username == s.me.username) return@update s
        val followed = if (username in s.followedUsers) s.followedUsers - username else s.followedUsers + username
        s.copy(followedUsers = followed)
    }

    fun addComment(videoId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        update { s ->
            val c = Comment(
                id = UUID.randomUUID().toString(),
                videoId = videoId,
                authorUsername = s.me.username,
                text = clean.take(300),
                createdAt = System.currentTimeMillis()
            )
            s.copy(comments = s.comments + c)
        }
    }

    fun setSound(on: Boolean) = update { it.copy(soundOn = on) }

    /** Mengembalikan null jika berhasil, atau kode galat: "username". */
    fun saveProfile(username: String, displayName: String, bio: String): String? {
        val u = username.trim()
        if (!USERNAME_REGEX.matches(u)) return "username"
        update { s ->
            val me = UserProfile(u, displayName.trim().ifEmpty { u }.take(40), bio.trim().take(120))
            s.copy(
                me = me,
                videos = s.videos.map {
                    if (it.isLocal) it.copy(authorUsername = me.username, authorName = me.displayName) else it
                }
            )
        }
        return null
    }

    /** Menyalin video pilihan pengguna ke penyimpanan aplikasi, lalu menambahkannya ke feed. */
    suspend fun addUploadedVideo(source: Uri, caption: String): Boolean = withContext(Dispatchers.IO) {
        val id = "u_" + UUID.randomUUID().toString()
        val target = File(videoDir, "$id.mp4")
        try {
            val input = appContext.contentResolver.openInputStream(source) ?: return@withContext false
            input.use { ins -> target.outputStream().use { out -> ins.copyTo(out) } }
            if (target.length() == 0L) {
                target.delete()
                return@withContext false
            }
            update { s ->
                val v = Video(
                    id = id,
                    authorUsername = s.me.username,
                    authorName = s.me.displayName,
                    caption = caption.trim().take(150),
                    videoUrl = Uri.fromFile(target).toString(),
                    likeCount = 0,
                    commentCount = 0,
                    shareCount = 0,
                    isLocal = true,
                    createdAt = System.currentTimeMillis()
                )
                s.copy(videos = listOf(v) + s.videos)
            }
            true
        } catch (e: Exception) {
            target.delete()
            false
        }
    }

    fun deleteUploaded(videoId: String) {
        update { s ->
            val v = s.videos.firstOrNull { it.id == videoId && it.isLocal } ?: return@update s
            File(videoDir, "${v.id}.mp4").delete()
            s.copy(
                videos = s.videos - v,
                likedIds = s.likedIds - videoId,
                comments = s.comments.filterNot { it.videoId == videoId }
            )
        }
    }

    fun resetAll() {
        videoDir.listFiles()?.forEach { it.delete() }
        prefs.edit().clear().apply()
        _state.value = defaultState()
    }

    // ---------- Penyimpanan ----------

    private fun update(block: (AppState) -> AppState) {
        _state.update(block)
        persist(_state.value)
    }

    private fun defaultState() = AppState(
        me = SeedData.defaultProfile,
        videos = SeedData.videos,
        likedIds = emptySet(),
        followedUsers = SeedData.defaultFollowed,
        comments = emptyList(),
        soundOn = true
    )

    private fun persist(s: AppState) {
        val profile = JSONObject()
            .put("username", s.me.username)
            .put("displayName", s.me.displayName)
            .put("bio", s.me.bio)
        val comments = JSONArray()
        s.comments.forEach {
            comments.put(
                JSONObject()
                    .put("id", it.id).put("videoId", it.videoId)
                    .put("author", it.authorUsername).put("text", it.text)
                    .put("createdAt", it.createdAt)
            )
        }
        val uploads = JSONArray()
        s.videos.filter { it.isLocal }.forEach {
            uploads.put(
                JSONObject()
                    .put("id", it.id).put("url", it.videoUrl)
                    .put("caption", it.caption).put("createdAt", it.createdAt)
            )
        }
        prefs.edit()
            .putString(K_PROFILE, profile.toString())
            .putString(K_LIKED, JSONArray(s.likedIds.toList()).toString())
            .putString(K_FOLLOWED, JSONArray(s.followedUsers.toList()).toString())
            .putString(K_COMMENTS, comments.toString())
            .putString(K_UPLOADS, uploads.toString())
            .putBoolean(K_SOUND, s.soundOn)
            .apply()
    }

    private fun load(): AppState {
        val base = defaultState()
        return try {
            val me = prefs.getString(K_PROFILE, null)?.let {
                val o = JSONObject(it)
                UserProfile(o.getString("username"), o.getString("displayName"), o.optString("bio"))
            } ?: base.me

            val uploads = parseArray(prefs.getString(K_UPLOADS, null)).mapNotNull { o ->
                val id = o.getString("id")
                // Lewati video unggahan yang berkasnya sudah hilang.
                if (!File(videoDir, "$id.mp4").exists()) return@mapNotNull null
                Video(
                    id = id,
                    authorUsername = me.username,
                    authorName = me.displayName,
                    caption = o.optString("caption"),
                    videoUrl = o.getString("url"),
                    likeCount = 0, commentCount = 0, shareCount = 0,
                    isLocal = true,
                    createdAt = o.optLong("createdAt")
                )
            }.sortedByDescending { it.createdAt }

            val comments = parseArray(prefs.getString(K_COMMENTS, null)).map { o ->
                Comment(
                    id = o.getString("id"),
                    videoId = o.getString("videoId"),
                    authorUsername = o.getString("author"),
                    text = o.getString("text"),
                    createdAt = o.optLong("createdAt")
                )
            }

            AppState(
                me = me,
                videos = uploads + SeedData.videos,
                likedIds = parseStrings(prefs.getString(K_LIKED, null)),
                followedUsers = if (prefs.contains(K_FOLLOWED)) parseStrings(prefs.getString(K_FOLLOWED, null)) else base.followedUsers,
                comments = comments,
                soundOn = prefs.getBoolean(K_SOUND, true)
            )
        } catch (e: Exception) {
            base
        }
    }

    private fun parseArray(json: String?): List<JSONObject> {
        if (json.isNullOrEmpty()) return emptyList()
        val arr = JSONArray(json)
        return (0 until arr.length()).map { arr.getJSONObject(it) }
    }

    private fun parseStrings(json: String?): Set<String> {
        if (json.isNullOrEmpty()) return emptySet()
        val arr = JSONArray(json)
        return (0 until arr.length()).map { arr.getString(it) }.toSet()
    }

    companion object {
        val USERNAME_REGEX = Regex("^[a-z0-9._]{3,20}$")
        private const val K_PROFILE = "profile"
        private const val K_LIKED = "liked"
        private const val K_FOLLOWED = "followed"
        private const val K_COMMENTS = "comments"
        private const val K_UPLOADS = "uploads"
        private const val K_SOUND = "sound"
    }
}

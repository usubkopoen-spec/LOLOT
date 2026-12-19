package com.sontoloyo.lolot.data

/** Satu video di feed. [likeCount] dan [commentCount] adalah angka dasar (tanpa suka/komentar milik pengguna). */
data class Video(
    val id: String,
    val authorUsername: String,
    val authorName: String,
    val caption: String,
    /** URL http(s) untuk video demo, atau file:// untuk video unggahan lokal. */
    val videoUrl: String,
    val likeCount: Int,
    val commentCount: Int,
    val shareCount: Int,
    /** true jika video diunggah pengguna dan disimpan di perangkat. */
    val isLocal: Boolean,
    val createdAt: Long
)

data class Comment(
    val id: String,
    val videoId: String,
    val authorUsername: String,
    val text: String,
    val createdAt: Long
)

data class UserProfile(
    val username: String,
    val displayName: String,
    val bio: String
)

/** Seluruh keadaan data aplikasi. Disimpan di perangkat (SharedPreferences). */
data class AppState(
    val me: UserProfile,
    val videos: List<Video>,
    val likedIds: Set<String>,
    val followedUsers: Set<String>,
    val comments: List<Comment>,
    val soundOn: Boolean
) {
    fun likesOf(video: Video): Int = video.likeCount + if (video.id in likedIds) 1 else 0

    fun commentsOf(videoId: String): List<Comment> =
        comments.filter { it.videoId == videoId }.sortedByDescending { it.createdAt }

    /** Hanya menghitung komentar nyata yang tersimpan, agar angka sama dengan isi daftar komentar. */
    fun commentCountOf(video: Video): Int = comments.count { it.videoId == video.id }

    val myVideos: List<Video> get() = videos.filter { it.isLocal }

    val myTotalLikes: Int get() = myVideos.sumOf { likesOf(it) }
}

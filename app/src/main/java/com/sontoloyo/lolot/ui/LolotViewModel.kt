package com.sontoloyo.lolot.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sontoloyo.lolot.data.AppState
import com.sontoloyo.lolot.data.LolotRepository
import com.sontoloyo.lolot.data.Video
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LolotViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LolotRepository(app)

    val state: StateFlow<AppState> = repo.state

    fun toggleLike(video: Video) = repo.toggleLike(video.id)

    fun toggleFollow(username: String) = repo.toggleFollow(username)

    fun addComment(videoId: String, text: String) = repo.addComment(videoId, text)

    fun setSound(on: Boolean) = repo.setSound(on)

    /** @return null jika berhasil, "username" jika nama pengguna tidak valid. */
    fun saveProfile(username: String, displayName: String, bio: String): String? =
        repo.saveProfile(username, displayName, bio)

    fun upload(uri: Uri, caption: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(repo.addUploadedVideo(uri, caption)) }
    }

    fun deleteUploaded(videoId: String) = repo.deleteUploaded(videoId)

    fun resetAll() = repo.resetAll()
}

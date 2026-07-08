package com.happyenglish.leju.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happyenglish.leju.data.AppRepository
import com.happyenglish.leju.data.local.FavoriteEntity
import com.happyenglish.leju.data.model.SentenceDto
import com.happyenglish.leju.data.model.UserProfile
import com.happyenglish.leju.util.ErrorMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class LotteryState(
    val sentence: FavoriteEntity? = null,
    val revealed: Boolean = false
)

class AppViewModel(private val repo: AppRepository) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _loggedIn = MutableStateFlow(repo.isLoggedIn)
    val loggedIn: StateFlow<Boolean> = _loggedIn.asStateFlow()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _hot = MutableStateFlow<List<SentenceDto>>(emptyList())
    val hot: StateFlow<List<SentenceDto>> = _hot.asStateFlow()

    private val _plaza = MutableStateFlow<List<SentenceDto>>(emptyList())
    val plaza: StateFlow<List<SentenceDto>> = _plaza.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val favorites = repo.observeFavorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _lottery = MutableStateFlow(LotteryState())
    val lottery: StateFlow<LotteryState> = _lottery.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _uploadLoading = MutableStateFlow(false)
    val uploadLoading: StateFlow<Boolean> = _uploadLoading.asStateFlow()

    private val _actionLoading = MutableStateFlow(false)
    val actionLoading: StateFlow<Boolean> = _actionLoading.asStateFlow()

    init {
        if (repo.isLoggedIn) {
            refreshAll()
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun showError(error: Throwable) {
        _message.value = ErrorMapper.toUserMessage(error)
    }

    fun showError(message: String) {
        _message.value = message
    }

    fun showSuccess(message: String) {
        _message.value = message
    }

    private suspend fun <T> runUserAction(
        loading: MutableStateFlow<Boolean>? = null,
        onSuccessMessage: String? = null,
        block: suspend () -> T
    ): Result<T> {
        if (loading != null) loading.value = true
        val result = runCatching { block() }
            .onFailure { _message.value = ErrorMapper.toUserMessage(it) }
            .onSuccess { if (onSuccessMessage != null) _message.value = onSuccessMessage }
        if (loading != null) loading.value = false
        return result
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            showError("请输入用户名和密码")
            return
        }
        viewModelScope.launch {
            runUserAction(_authLoading) { repo.login(username, password) }
                .onSuccess {
                    _loggedIn.value = true
                    _profile.value = it
                    refreshAll(showError = false)
                }
        }
    }

    fun register(username: String, password: String, nickname: String?) {
        if (username.isBlank() || password.isBlank()) {
            showError("请输入用户名和密码")
            return
        }
        if (password.length < 6) {
            showError("密码至少 6 位")
            return
        }
        viewModelScope.launch {
            runUserAction(_authLoading) { repo.register(username, password, nickname) }
                .onSuccess {
                    _loggedIn.value = true
                    _profile.value = it
                    refreshAll(showError = false)
                    showSuccess("注册成功")
                }
        }
    }

    fun logout() {
        repo.logout()
        _loggedIn.value = false
        _profile.value = null
        _hot.value = emptyList()
        _plaza.value = emptyList()
        _lottery.value = LotteryState()
        showSuccess("已退出登录")
    }

    fun refreshAll(showError: Boolean = true) {
        viewModelScope.launch {
            val result = runCatching {
                _profile.value = repo.profile()
                _hot.value = repo.hotSentences()
                _plaza.value = repo.plazaSentences()
                repo.refreshFavoritesCache()
            }
            if (result.isFailure && showError) {
                _message.value = ErrorMapper.toUserMessage(result.exceptionOrNull()!!)
            }
        }
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun syncFavorites() {
        viewModelScope.launch {
            runUserAction { repo.favorites(_searchQuery.value.ifBlank { null }) }
        }
    }

    fun toggleFavorite(sentence: SentenceDto) {
        viewModelScope.launch {
            runUserAction {
                if (sentence.isFavorited) {
                    repo.removeFavorite(sentence.id)
                    showSuccess("已取消收藏")
                } else {
                    repo.addFavorite(sentence.id)
                    showSuccess("收藏成功")
                }
                _hot.value = repo.hotSentences()
                _plaza.value = repo.plazaSentences()
            }
        }
    }

    fun drawLottery() {
        viewModelScope.launch {
            runUserAction {
                val list = repo.favorites()
                if (list.isEmpty()) {
                    showError("收藏为空，先去广场或上传句子吧")
                    _lottery.value = LotteryState()
                } else {
                    val picked = list.random()
                    _lottery.value = LotteryState(
                        sentence = FavoriteEntity(
                            id = picked.id,
                            chineseText = picked.chineseText,
                            englishText = picked.englishText,
                            audioUrl = picked.audioUrl,
                            sourceType = picked.sourceType,
                            favoriteCount = picked.favoriteCount,
                            createdAt = picked.createdAt
                        ),
                        revealed = false
                    )
                }
            }
        }
    }

    fun revealLottery() {
        val sentence = _lottery.value.sentence
        if (sentence == null) {
            showError("请先点击抽奖")
            return
        }
        _lottery.value = _lottery.value.copy(revealed = true)
    }

    fun uploadSentence(chinese: String, english: String?, audioFile: File, onSuccess: () -> Unit = {}) {
        if (chinese.isBlank()) {
            showError("请输入中文句子")
            return
        }
        if (!audioFile.exists() || audioFile.length() <= 0) {
            showError("音频文件无效，请重新选择")
            return
        }
        viewModelScope.launch {
            runUserAction(_uploadLoading, onSuccessMessage = "上传成功") {
                repo.uploadSentence(chinese, english, audioFile)
            }.onSuccess { onSuccess() }
        }
    }

    fun updateProfile(nickname: String) {
        if (nickname.isBlank()) {
            showError("请输入昵称")
            return
        }
        viewModelScope.launch {
            runUserAction(_actionLoading, onSuccessMessage = "资料已更新") {
                repo.updateProfile(nickname)
                _profile.value = repo.profile()
            }
        }
    }

    fun changePassword(oldPassword: String, newPassword: String) {
        if (oldPassword.isBlank() || newPassword.isBlank()) {
            showError("请输入原密码和新密码")
            return
        }
        if (newPassword.length < 6) {
            showError("新密码至少 6 位")
            return
        }
        viewModelScope.launch {
            runUserAction(_actionLoading, onSuccessMessage = "密码已修改") {
                repo.changePassword(oldPassword, newPassword)
            }
        }
    }

    class Factory(private val repo: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
                return AppViewModel(repo) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

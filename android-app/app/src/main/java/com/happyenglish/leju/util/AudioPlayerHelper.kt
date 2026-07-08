package com.happyenglish.leju.util

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class AudioPlayerHelper(context: Context) {
    private val appContext = context.applicationContext
    private var player: ExoPlayer? = null
    private var onError: ((String) -> Unit)? = null

    fun setOnErrorListener(listener: (String) -> Unit) {
        onError = listener
    }

    fun play(url: String) {
        if (url.isBlank()) {
            onError?.invoke("音频地址无效")
            return
        }
        val exoPlayer = player ?: ExoPlayer.Builder(appContext).build().also {
            player = it
            it.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    onError?.invoke("音频播放失败，请检查网络或文件是否存在")
                }
            })
        }
        runCatching {
            exoPlayer.stop()
            exoPlayer.setMediaItem(MediaItem.fromUri(url))
            exoPlayer.prepare()
            exoPlayer.play()
        }.onFailure {
            onError?.invoke("无法播放音频：${it.message ?: "未知错误"}")
        }
    }

    fun release() {
        player?.release()
        player = null
    }
}

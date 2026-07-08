package com.happyenglish.leju

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.happyenglish.leju.data.AppRepository
import com.happyenglish.leju.data.api.RetrofitClient
import com.happyenglish.leju.data.local.LeJuDatabase
import com.happyenglish.leju.data.local.TokenStore
import com.happyenglish.leju.ui.AppMessageHost
import com.happyenglish.leju.ui.AppViewModel
import com.happyenglish.leju.ui.screens.LoginScreen
import com.happyenglish.leju.ui.screens.MainScreen
import com.happyenglish.leju.ui.theme.BgTop
import com.happyenglish.leju.ui.theme.LeJuTheme
import com.happyenglish.leju.util.AudioPlayerHelper

class MainActivity : ComponentActivity() {
    private lateinit var audioPlayer: AudioPlayerHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        audioPlayer = AudioPlayerHelper(this)

        val tokenStore = TokenStore(applicationContext)
        val api = RetrofitClient.create(tokenStore)
        val repo = AppRepository(api, LeJuDatabase.get(this).favoriteDao(), tokenStore)

        setContent {
            LeJuTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = BgTop) {
                    val vm: AppViewModel = viewModel(factory = AppViewModel.Factory(repo))
                    val loggedIn by vm.loggedIn.collectAsState()

                    audioPlayer.setOnErrorListener { msg -> vm.showError(msg) }

                    val playAudio: (String) -> Unit = { path ->
                        audioPlayer.play(RetrofitClient.absoluteUrl(path))
                    }

                    AppMessageHost(vm) {
                        if (loggedIn) {
                            MainScreen(vm, playAudio)
                        } else {
                            LoginScreen(vm)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        audioPlayer.release()
        super.onDestroy()
    }
}

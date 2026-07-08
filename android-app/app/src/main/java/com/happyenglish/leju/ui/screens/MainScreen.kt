package com.happyenglish.leju.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.happyenglish.leju.ui.AppViewModel

@Composable
fun MainScreen(viewModel: AppViewModel, playAudio: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    var showUpload by remember { mutableStateOf(false) }

    if (showUpload) {
        UploadScreen(viewModel) { showUpload = false }
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("首页") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.Explore, null) },
                    label = { Text("广场") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.Bookmark, null) },
                    label = { Text("收藏") }
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Icon(Icons.Default.Casino, null) },
                    label = { Text("抽奖") }
                )
                NavigationBarItem(
                    selected = tab == 4,
                    onClick = { tab = 4 },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("我的") }
                )
            }
        }
    ) { padding ->
        when (tab) {
            0 -> HomeScreen(viewModel, onNavigateLottery = { tab = 3 }, onNavigateUpload = { showUpload = true }, playAudio)
            1 -> PlazaScreen(viewModel, playAudio)
            2 -> FavoritesScreen(viewModel, playAudio)
            3 -> LotteryScreen(viewModel, playAudio)
            4 -> ProfileScreen(viewModel)
        }
    }
}

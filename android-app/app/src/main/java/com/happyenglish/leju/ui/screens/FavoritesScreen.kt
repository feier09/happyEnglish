package com.happyenglish.leju.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyenglish.leju.ui.AppViewModel

@Composable
fun FavoritesScreen(viewModel: AppViewModel, playAudio: (String) -> Unit) {
    val favorites by viewModel.favorites.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val filtered = remember(favorites, query) {
        if (query.isBlank()) favorites
        else favorites.filter { it.chineseText.contains(query) }
    }

    LaunchedEffect(Unit) {
        viewModel.syncFavorites()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("我的收藏", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::updateSearchQuery,
            label = { Text("搜索中文句子") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.chineseText, fontWeight = FontWeight.Medium)
                            item.englishText?.let { Text(it, fontSize = 13.sp) }
                        }
                        IconButton(onClick = { playAudio(item.audioUrl) }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "播放")
                        }
                    }
                }
            }
        }
    }
}

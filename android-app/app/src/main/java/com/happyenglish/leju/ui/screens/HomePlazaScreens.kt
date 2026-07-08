package com.happyenglish.leju.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyenglish.leju.data.model.SentenceDto
import com.happyenglish.leju.ui.AppViewModel

@Composable
fun HomeScreen(viewModel: AppViewModel, onNavigateLottery: () -> Unit, onNavigateUpload: () -> Unit, playAudio: (String) -> Unit) {
    val hot by viewModel.hot.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("乐句", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("想到中文，秒听英文", modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(modifier = Modifier.weight(1f).clickableSafe { onNavigateLottery() }) {
                Text("抽奖复习", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Medium)
            }
            Card(modifier = Modifier.weight(1f).clickableSafe { onNavigateUpload() }) {
                Text("上传句子", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Medium)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("热门官方句", fontWeight = FontWeight.SemiBold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(hot, key = { it.id }) { sentence ->
                SentenceCard(sentence, viewModel, playAudio)
            }
        }
    }
}

@Composable
fun PlazaScreen(viewModel: AppViewModel, playAudio: (String) -> Unit) {
    val plaza by viewModel.plaza.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("发现广场", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(plaza, key = { it.id }) { sentence ->
                SentenceCard(sentence, viewModel, playAudio)
            }
        }
    }
}

@Composable
fun SentenceCard(sentence: SentenceDto, viewModel: AppViewModel, playAudio: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sentence.chineseText, fontWeight = FontWeight.Medium)
                sentence.englishText?.let { Text(it, fontSize = 13.sp) }
                Text("收藏 ${sentence.favoriteCount}", fontSize = 12.sp)
            }
            IconButton(onClick = { playAudio(sentence.audioUrl) }) {
                Icon(Icons.Default.PlayArrow, contentDescription = "播放")
            }
            IconButton(onClick = { viewModel.toggleFavorite(sentence) }) {
                Icon(
                    if (sentence.isFavorited) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "收藏"
                )
            }
        }
    }
}

private fun Modifier.clickableSafe(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable { onClick() })

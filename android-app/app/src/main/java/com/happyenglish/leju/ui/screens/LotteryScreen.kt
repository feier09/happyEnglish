package com.happyenglish.leju.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyenglish.leju.ui.AppViewModel

@Composable
fun LotteryScreen(viewModel: AppViewModel, playAudio: (String) -> Unit) {
    val lottery by viewModel.lottery.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("抽奖复习", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("从收藏中随机抽一句", modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
        Text(
            text = lottery.sentence?.chineseText ?: "点击下方按钮开始抽奖",
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        if (!lottery.revealed && lottery.sentence != null) {
            Text("先在心里说英文", modifier = Modifier.padding(top = 16.dp))
        }
        if (lottery.revealed) {
            lottery.sentence?.englishText?.let {
                Text(it, modifier = Modifier.padding(top = 16.dp), textAlign = TextAlign.Center)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { viewModel.drawLottery() },
            modifier = Modifier.fillMaxWidth(),
            enabled = favorites.isNotEmpty()
        ) {
            Text("抽奖")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                viewModel.revealLottery()
                lottery.sentence?.audioUrl?.let(playAudio)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = lottery.sentence != null && !lottery.revealed
        ) {
            Text("揭晓答案")
        }
        Text("收藏共 ${favorites.size} 条", modifier = Modifier.padding(top = 16.dp))
    }
}

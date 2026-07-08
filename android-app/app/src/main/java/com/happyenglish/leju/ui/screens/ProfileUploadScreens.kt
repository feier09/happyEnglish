package com.happyenglish.leju.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyenglish.leju.ui.AppViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun UploadScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var chinese by rememberSaveable { mutableStateOf("") }
    var english by rememberSaveable { mutableStateOf("") }
    var audioUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var audioName by rememberSaveable { mutableStateOf("") }
    val loading by viewModel.uploadLoading.collectAsState()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            audioUri = uri
            audioName = uri.lastPathSegment ?: "已选择音频"
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack, enabled = !loading) { Text("← 返回") }
        Text("上传句子", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = chinese,
            onValueChange = { chinese = it },
            label = { Text("中文句子 *") },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = english,
            onValueChange = { english = it },
            label = { Text("英文文本（可选）") },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { picker.launch("audio/*") },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (audioName.isBlank()) "选择音频文件" else audioName)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val uri = audioUri ?: run {
                    viewModel.showError("请先选择音频文件")
                    return@Button
                }
                val temp = File(context.cacheDir, "upload_${System.currentTimeMillis()}.mp3")
                val copied = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(temp).use { output -> input.copyTo(output) }
                    } ?: throw IllegalStateException("无法读取音频文件")
                }
                if (copied.isFailure) {
                    viewModel.showError(copied.exceptionOrNull() ?: Exception("无法读取音频文件"))
                    return@Button
                }
                viewModel.uploadSentence(chinese, english.ifBlank { null }, temp) { onBack() }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading && chinese.isNotBlank() && audioUri != null
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.height(20.dp))
            } else {
                Text("上传并加入收藏")
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: AppViewModel) {
    val profile by viewModel.profile.collectAsState()
    val loading by viewModel.actionLoading.collectAsState()
    var nickname by rememberSaveable { mutableStateOf("") }
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("个人中心", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Text("用户名：${profile?.username ?: ""}")
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text("昵称") },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { viewModel.updateProfile(nickname) },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "保存中…" else "保存昵称")
        }
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = oldPassword,
            onValueChange = { oldPassword = it },
            label = { Text("原密码") },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("新密码") },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { viewModel.changePassword(oldPassword, newPassword) },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "提交中…" else "修改密码")
        }
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedButton(onClick = { viewModel.logout() }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("退出登录")
        }
    }
}

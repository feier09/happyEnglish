<script setup>
import { onMounted, ref } from 'vue'
import api, { unwrap } from '../api/client'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['profile-updated'])

const profile = ref({ username: '', nickname: '', avatarUrl: '' })
const nickname = ref('')
const oldPassword = ref('')
const newPassword = ref('')
const savingProfile = ref(false)
const savingPassword = ref(false)

async function loadProfile() {
  profile.value = unwrap(await api.get('/api/admin/me'))
  nickname.value = profile.value.nickname || ''
}

async function saveProfile() {
  if (!nickname.value.trim()) {
    ElMessage.warning('请输入昵称')
    return
  }
  savingProfile.value = true
  try {
    unwrap(await api.put('/api/admin/profile', { nickname: nickname.value.trim(), avatarUrl: profile.value.avatarUrl }))
    await loadProfile()
    localStorage.setItem('admin_profile', JSON.stringify(profile.value))
    emit('profile-updated')
    ElMessage.success('资料已更新')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    savingProfile.value = false
  }
}

async function savePassword() {
  if (!oldPassword.value || !newPassword.value) {
    ElMessage.warning('请填写原密码和新密码')
    return
  }
  savingPassword.value = true
  try {
    unwrap(await api.put('/api/admin/password', {
      oldPassword: oldPassword.value,
      newPassword: newPassword.value
    }))
    oldPassword.value = ''
    newPassword.value = ''
    ElMessage.success('密码修改成功')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    savingPassword.value = false
  }
}

onMounted(loadProfile)
</script>

<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="card profile-card">
          <div class="avatar-wrap">
            <el-avatar :size="88" class="avatar">{{ (profile.nickname || profile.username || '管').slice(0, 1) }}</el-avatar>
          </div>
          <h3>{{ profile.nickname || profile.username }}</h3>
          <p class="username">@{{ profile.username }}</p>
          <el-tag type="success" effect="light">管理员</el-tag>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="card">
          <template #header>
            <div class="card-title">基本资料</div>
          </template>
          <el-form label-width="88px">
            <el-form-item label="登录账号">
              <el-input v-model="profile.username" disabled />
            </el-form-item>
            <el-form-item label="显示昵称">
              <el-input v-model="nickname" placeholder="用于后台展示的名称" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="card">
          <template #header>
            <div class="card-title">安全设置</div>
          </template>
          <el-form label-width="88px">
            <el-form-item label="原密码">
              <el-input v-model="oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="newPassword" type="password" show-password placeholder="至少 6 位" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingPassword" @click="savePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.profile-page {
  max-width: 1100px;
}

.card {
  border-radius: 16px;
  margin-bottom: 20px;
}

.profile-card {
  text-align: center;
  padding-top: 12px;
}

.avatar-wrap {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.avatar {
  background: linear-gradient(135deg, #5b7cfa, #3f5de0);
  font-size: 32px;
}

.profile-card h3 {
  margin: 0;
  font-size: 22px;
}

.username {
  color: #6b7280;
  margin: 8px 0 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
}
</style>

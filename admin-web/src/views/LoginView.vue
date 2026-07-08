<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Headset, Lock, User } from '@element-plus/icons-vue'
import api, { unwrap } from '../api/client'
import { ElMessage } from 'element-plus'

const router = useRouter()
const username = ref('admin')
const password = ref('admin123')
const loading = ref(false)

async function login() {
  if (!username.value || !password.value) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = unwrap(await api.post('/api/admin/login', {
      username: username.value,
      password: password.value
    }))
    localStorage.setItem('admin_token', data.token)
    localStorage.setItem('admin_profile', JSON.stringify(data.admin))
    ElMessage.success('登录成功')
    router.push('/sentences')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <section class="hero">
      <div class="hero-badge">
        <el-icon><Headset /></el-icon>
        Happy English Admin
      </div>
      <h1>乐句管理后台</h1>
      <p>维护官方句子库、音频素材与管理员账号。让「想到中文，秒听英文」的内容持续更新。</p>
      <ul class="hero-list">
        <li>官方句子与音频上传</li>
        <li>收藏热度与内容维护</li>
        <li>管理员资料与安全设置</li>
      </ul>
    </section>

    <section class="panel">
      <div class="panel-card">
        <div class="panel-header">
          <div class="panel-icon">
            <el-icon><User /></el-icon>
          </div>
          <div>
            <h2>欢迎回来</h2>
            <p>请登录管理员账号</p>
          </div>
        </div>

        <el-form label-position="top" @submit.prevent="login">
          <el-form-item label="管理员账号">
            <el-input v-model="username" size="large" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item label="登录密码">
            <el-input
              v-model="password"
              size="large"
              type="password"
              show-password
              placeholder="请输入密码"
              @keyup.enter="login"
            />
          </el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="login">
            <el-icon v-if="!loading"><Lock /></el-icon>
            登录后台
          </el-button>
        </el-form>
      </div>
    </section>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  background: #f5f7fb;
}

.hero {
  padding: 72px 64px;
  color: #fff;
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.12), transparent 30%),
    linear-gradient(145deg, #3f5de0 0%, #5b7cfa 45%, #7c93ff 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  width: fit-content;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  font-size: 13px;
  margin-bottom: 24px;
}

.hero h1 {
  margin: 0;
  font-size: 44px;
  line-height: 1.15;
}

.hero p {
  max-width: 520px;
  margin: 18px 0 0;
  font-size: 16px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.88);
}

.hero-list {
  margin: 28px 0 0;
  padding-left: 18px;
  line-height: 2;
  color: rgba(255, 255, 255, 0.92);
}

.panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px;
}

.panel-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 24px;
  padding: 36px;
  box-shadow: 0 24px 60px rgba(31, 41, 55, 0.08);
}

.panel-header {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 28px;
}

.panel-icon {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: #eef2ff;
  color: #5b7cfa;
  display: grid;
  place-items: center;
  font-size: 24px;
}

.panel-header h2 {
  margin: 0;
  font-size: 24px;
}

.panel-header p {
  margin: 6px 0 0;
  color: #6b7280;
}

.submit-btn {
  width: 100%;
  margin-top: 8px;
  height: 46px;
  border: none;
  background: linear-gradient(135deg, #5b7cfa, #3f5de0);
}

@media (max-width: 960px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .hero {
    padding: 48px 28px;
  }

  .hero h1 {
    font-size: 34px;
  }
}
</style>

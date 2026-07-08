<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Document,
  Expand,
  Fold,
  Headset,
  SwitchButton,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import api, { unwrap } from '../api/client'

const route = useRoute()
const router = useRouter()
const collapsed = ref(false)
const profile = ref(loadProfile())

function loadProfile() {
  try {
    return JSON.parse(localStorage.getItem('admin_profile') || '{}')
  } catch {
    return {}
  }
}

const displayName = computed(() => profile.value.nickname || profile.value.username || '管理员')
const activeMenu = computed(() => route.path)

async function refreshProfile() {
  try {
    profile.value = unwrap(await api.get('/api/admin/me'))
    localStorage.setItem('admin_profile', JSON.stringify(profile.value))
  } catch {
    /* ignore */
  }
}

function logout() {
  localStorage.removeItem('admin_token')
  localStorage.removeItem('admin_profile')
  router.push('/login')
}

onMounted(refreshProfile)
</script>

<template>
  <el-container class="admin-layout">
    <el-aside :width="collapsed ? '72px' : '240px'" class="sidebar">
      <div class="brand">
        <div class="brand-icon">乐</div>
        <div v-if="!collapsed" class="brand-text">
          <strong>乐句</strong>
          <span>管理后台</span>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        router
        background-color="transparent"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
        class="sidebar-menu"
      >
        <el-menu-item index="/sentences">
          <el-icon><Document /></el-icon>
          <span>句子管理</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <el-button text class="collapse-btn" @click="collapsed = !collapsed">
          <el-icon><component :is="collapsed ? Expand : Fold" /></el-icon>
        </el-button>
      </div>
    </el-aside>

    <el-container class="main-wrap">
      <el-header class="topbar">
        <div class="topbar-left">
          <h1>{{ route.meta.title || '乐句管理后台' }}</h1>
          <p>维护官方句子与管理员账号</p>
        </div>
        <div class="topbar-right">
          <el-dropdown trigger="click">
            <div class="user-chip">
              <el-avatar :size="36" class="avatar">{{ displayName.slice(0, 1) }}</el-avatar>
              <div class="user-meta">
                <strong>{{ displayName }}</strong>
                <span>{{ profile.username }}</span>
              </div>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/profile')">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item divided @click="logout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="content">
        <router-view @profile-updated="refreshProfile" />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.sidebar {
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  transition: width 0.2s ease;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px;
}

.brand-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: linear-gradient(135deg, #5b7cfa, #3f5de0);
  display: grid;
  place-items: center;
  font-size: 20px;
  font-weight: 700;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.brand-text strong {
  font-size: 18px;
}

.brand-text span {
  font-size: 12px;
  color: #94a3b8;
}

.sidebar-menu {
  border-right: none;
  flex: 1;
}

.sidebar-menu :deep(.el-menu-item) {
  margin: 4px 12px;
  border-radius: 10px;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: rgba(91, 124, 250, 0.22) !important;
}

.sidebar-footer {
  padding: 12px;
}

.collapse-btn {
  color: #cbd5e1;
  width: 100%;
}

.main-wrap {
  background: var(--leju-bg);
}

.topbar {
  height: auto;
  padding: 20px 28px;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.topbar-left h1 {
  margin: 0;
  font-size: 22px;
}

.topbar-left p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 12px;
}

.user-chip:hover {
  background: #f3f4f6;
}

.avatar {
  background: linear-gradient(135deg, #5b7cfa, #3f5de0);
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-meta span {
  font-size: 12px;
  color: #6b7280;
}

.content {
  padding: 24px 28px 32px;
}
</style>

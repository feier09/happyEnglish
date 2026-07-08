<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import api, { unwrap } from '../api/client'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref([])
const total = ref(0)
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const pageSize = ref(20)

const editVisible = ref(false)
const passwordVisible = ref(false)
const editing = ref(null)
const editForm = ref({ nickname: '', isEnabled: true })
const passwordForm = ref({ newPassword: '' })

const enabledCount = computed(() => users.value.filter((u) => u.isEnabled).length)
const disabledCount = computed(() => users.value.filter((u) => !u.isEnabled).length)

async function load() {
  loading.value = true
  try {
    const params = { page: page.value, pageSize: pageSize.value }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const data = unwrap(await api.get('/api/admin/users', { params }))
    users.value = data.items
    total.value = data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

function openEdit(row) {
  editing.value = row
  editForm.value = {
    nickname: row.nickname || '',
    isEnabled: row.isEnabled
  }
  editVisible.value = true
}

function openResetPassword(row) {
  editing.value = row
  passwordForm.value = { newPassword: '' }
  passwordVisible.value = true
}

async function submitEdit() {
  try {
    unwrap(
      await api.put(`/api/admin/users/${editing.value.id}`, {
        nickname: editForm.value.nickname,
        isEnabled: editForm.value.isEnabled
      })
    )
    ElMessage.success('用户已更新')
    editVisible.value = false
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function submitPassword() {
  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  try {
    unwrap(
      await api.put(`/api/admin/users/${editing.value.id}/password`, {
        newPassword: passwordForm.value.newPassword
      })
    )
    ElMessage.success('密码已重置')
    passwordVisible.value = false
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function toggleEnabled(row) {
  const next = !row.isEnabled
  const action = next ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定${action}用户「${row.username}」？`, `${action}确认`, {
    type: 'warning'
  })
  try {
    unwrap(
      await api.put(`/api/admin/users/${row.id}`, {
        isEnabled: next
      })
    )
    ElMessage.success(`已${action}`)
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function remove(row) {
  await ElMessageBox.confirm(
    `确定删除用户「${row.username}」？将同时删除其收藏与上传的句子，此操作不可恢复。`,
    '删除确认',
    { type: 'warning' }
  )
  try {
    unwrap(await api.delete(`/api/admin/users/${row.id}`))
    ElMessage.success('用户已删除')
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function formatDate(value) {
  if (!value) return '-'
  return new Date(value).toLocaleString('zh-CN')
}

onMounted(load)
</script>

<template>
  <div class="users-page">
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :sm="8">
        <div class="stat-card">
          <span>注册用户</span>
          <strong>{{ total }}</strong>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="stat-card accent">
          <span>当前页正常</span>
          <strong>{{ enabledCount }}</strong>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="stat-card warn">
          <span>当前页禁用</span>
          <strong>{{ disabledCount }}</strong>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="toolbar">
          <div class="toolbar-left">
            <h2>用户管理</h2>
            <p>维护 App 注册用户：编辑资料、禁用账号、重置密码或删除用户</p>
          </div>
          <div class="toolbar-right">
            <el-input
              v-model="keyword"
              placeholder="搜索用户名 / 昵称"
              clearable
              class="search-input"
              @keyup.enter="search"
            >
              <template #append>
                <el-button :icon="Search" @click="search" />
              </template>
            </el-input>
            <el-button :icon="Refresh" @click="load">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="users" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120">
          <template #default="{ row }">{{ row.nickname || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'danger'" size="small">
              {{ row.isEnabled ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="favoriteCount" label="收藏" width="80" align="center" />
        <el-table-column prop="sentenceCount" label="上传" width="80" align="center" />
        <el-table-column label="注册时间" min-width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="openResetPassword(row)">重置密码</el-button>
            <el-button link :type="row.isEnabled ? 'warning' : 'success'" @click="toggleEnabled(row)">
              {{ row.isEnabled ? '禁用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="load"
          @size-change="search"
        />
      </div>
    </el-card>

    <el-dialog v-model="editVisible" title="编辑用户" width="420px">
      <el-form label-width="80px">
        <el-form-item label="用户名">
          <el-input :model-value="editing?.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="昵称" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.isEnabled" active-text="正常" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordVisible" title="重置密码" width="420px">
      <el-form label-width="80px">
        <el-form-item label="用户">
          <el-input :model-value="editing?.username" disabled />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            placeholder="至少 6 位"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.users-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stats-row .stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.06);
}

.stat-card span {
  display: block;
  color: #64748b;
  font-size: 13px;
  margin-bottom: 8px;
}

.stat-card strong {
  font-size: 28px;
  color: #0f172a;
}

.stat-card.accent strong {
  color: #5b7cfa;
}

.stat-card.warn strong {
  color: #f59e0b;
}

.table-card {
  border-radius: 12px;
  border: none;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  flex-wrap: wrap;
}

.toolbar-left h2 {
  margin: 0 0 4px;
  font-size: 18px;
  color: #0f172a;
}

.toolbar-left p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.toolbar-right {
  display: flex;
  gap: 8px;
  align-items: center;
}

.search-input {
  width: 260px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

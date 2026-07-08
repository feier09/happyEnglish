<script setup>
import { computed, onMounted, ref } from 'vue'
import { Plus, Refresh } from '@element-plus/icons-vue'
import api, { unwrap } from '../api/client'
import { ElMessage, ElMessageBox } from 'element-plus'

const sentences = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const form = ref({ chineseText: '', englishText: '', status: 'approved' })
const audioFile = ref(null)

const totalCount = computed(() => sentences.value.length)
const totalFavorites = computed(() => sentences.value.reduce((sum, s) => sum + (s.favoriteCount || 0), 0))

async function load() {
  loading.value = true
  try {
    sentences.value = unwrap(await api.get('/api/admin/sentences'))
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = null
  form.value = { chineseText: '', englishText: '', status: 'approved' }
  audioFile.value = null
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = row
  form.value = {
    chineseText: row.chineseText,
    englishText: row.englishText || '',
    status: row.status || 'approved'
  }
  audioFile.value = null
  dialogVisible.value = true
}

function onFileChange(file) {
  audioFile.value = file.raw
}

async function submit() {
  if (!form.value.chineseText.trim()) {
    ElMessage.warning('请输入中文句子')
    return
  }
  try {
    if (editing.value) {
      unwrap(await api.put(`/api/admin/sentences/${editing.value.id}`, {
        chineseText: form.value.chineseText,
        englishText: form.value.englishText,
        status: form.value.status
      }))
      ElMessage.success('更新成功')
    } else {
      if (!audioFile.value) {
        ElMessage.warning('请上传音频')
        return
      }
      const fd = new FormData()
      fd.append('ChineseText', form.value.chineseText)
      if (form.value.englishText) fd.append('EnglishText', form.value.englishText)
      fd.append('audio', audioFile.value)
      unwrap(await api.post('/api/admin/sentences', fd))
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除「${row.chineseText}」？`, '删除确认', { type: 'warning' })
  try {
    unwrap(await api.delete(`/api/admin/sentences/${row.id}`))
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function audioUrl(path) {
  const base = import.meta.env.VITE_API_BASE_URL || 'http://localhost:5204'
  return `${base}${path}`
}

onMounted(load)
</script>

<template>
  <div class="sentences-page">
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :sm="12">
        <div class="stat-card">
          <span>官方句子</span>
          <strong>{{ totalCount }}</strong>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12">
        <div class="stat-card accent">
          <span>总收藏数</span>
          <strong>{{ totalFavorites }}</strong>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="toolbar">
          <div>
            <h3>官方句子列表</h3>
            <p>维护广场展示内容，支持上传音频与编辑状态</p>
          </div>
          <div class="toolbar-actions">
            <el-button :icon="Refresh" @click="load">刷新</el-button>
            <el-button type="primary" :icon="Plus" @click="openCreate">新增句子</el-button>
          </div>
        </div>
      </template>

      <el-table :data="sentences" v-loading="loading" stripe empty-text="暂无官方句子，点击右上角新增">
        <el-table-column prop="chineseText" label="中文" min-width="200" show-overflow-tooltip />
        <el-table-column prop="englishText" label="英文" min-width="200" show-overflow-tooltip />
        <el-table-column prop="favoriteCount" label="收藏数" width="100" align="center" />
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'approved' ? 'success' : 'info'" effect="light">
              {{ row.status === 'approved' ? '已上架' : row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="音频" min-width="220">
          <template #default="{ row }">
            <audio :src="audioUrl(row.audioUrl)" controls preload="none" class="audio-player" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑句子' : '新增句子'" width="560px" destroy-on-close>
      <el-form label-width="88px">
        <el-form-item label="中文句子">
          <el-input v-model="form.chineseText" type="textarea" :rows="2" placeholder="请输入中文句子" />
        </el-form-item>
        <el-form-item label="英文文本">
          <el-input v-model="form.englishText" type="textarea" :rows="2" placeholder="可选，便于对照" />
        </el-form-item>
        <el-form-item v-if="editing" label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="已上架" value="approved" />
            <el-option label="已下架" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!editing" label="音频文件">
          <el-upload :auto-upload="false" :limit="1" :on-change="onFileChange">
            <el-button>选择音频</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px 24px;
  box-shadow: 0 8px 24px rgba(31, 41, 55, 0.04);
  margin-bottom: 16px;
}

.stat-card span {
  display: block;
  color: #6b7280;
  margin-bottom: 8px;
}

.stat-card strong {
  font-size: 28px;
  color: #1f2937;
}

.stat-card.accent strong {
  color: #5b7cfa;
}

.table-card {
  border-radius: 16px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
}

.toolbar h3 {
  margin: 0;
}

.toolbar p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.toolbar-actions {
  display: flex;
  gap: 10px;
}

.audio-player {
  width: 100%;
  height: 36px;
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>

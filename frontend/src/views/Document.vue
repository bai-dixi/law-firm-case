<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-select v-model="query.caseId" placeholder="按案件筛选" clearable filterable style="width: 260px"
                 @change="loadData">
        <el-option v-for="c in cases" :key="c.id" :label="c.caseName" :value="c.id" />
      </el-select>
      <div class="flex-spacer"></div>
      <el-upload :show-file-list="false" :http-request="doUpload" :disabled="!form.caseId">
        <el-button type="success" :disabled="!form.caseId">
          <el-icon><Upload /></el-icon>上传文档
        </el-button>
      </el-upload>
    </div>

    <!-- 上传目标选择 -->
    <el-alert v-if="!form.caseId" type="info" :closable="false" style="margin-bottom: 12px"
              title="请先在右侧选择要上传文档的案件（上传后也可按案件筛选）" />
    <el-select v-model="form.caseId" placeholder="选择上传目标案件" filterable style="width: 300px; margin-bottom: 12px">
      <el-option v-for="c in cases" :key="c.id" :label="c.caseName" :value="c.id" />
    </el-select>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="fileName" label="文件名" min-width="220" show-overflow-tooltip />
      <el-table-column prop="caseName" label="所属案件" min-width="180" show-overflow-tooltip />
      <el-table-column label="大小" width="100">
        <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="uploadTime" label="上传时间" width="150">
        <template #default="{ row }">{{ formatTime(row.uploadTime) }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="download(row)">下载</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" background layout="total, prev, pager, next"
                   :total="total" v-model:current-page="query.pageNum"
                   v-model:page-size="query.pageSize" @change="loadData" />
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageCase, pageDocument, uploadDocument, deleteDocument, downloadDocument } from '../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const cases = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, caseId: null })
const form = reactive({ caseId: null })

const formatSize = (bytes) => {
  if (bytes == null) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}
const formatTime = (t) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageDocument(query)
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const loadCases = async () => {
  const res = await pageCase({ pageNum: 1, pageSize: 100 })
  cases.value = res.records
}

const doUpload = async ({ file }) => {
  if (!form.caseId) return ElMessage.warning('请先选择目标案件')
  const fd = new FormData()
  fd.append('file', file)
  fd.append('caseId', form.caseId)
  try {
    await uploadDocument(fd)
    ElMessage.success('上传成功')
    loadData()
  } catch (e) { /* 拦截器已提示 */ }
}

const download = async (row) => {
  try {
    const res = await downloadDocument(row.id)
    const blob = new Blob([res.data])
    const disposition = res.headers['content-disposition'] || ''
    let name = row.fileName
    const match = disposition.match(/filename\*=UTF-8''(.+)/)
    if (match) name = decodeURIComponent(match[1])
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = name
    a.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

const remove = (row) => {
  ElMessageBox.confirm(`确定删除文档「${row.fileName}」吗？`, '警告', { type: 'warning' })
    .then(async () => {
      await deleteDocument(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => {
  loadData()
  loadCases()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  align-items: center;
}
.flex-spacer { flex: 1; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>

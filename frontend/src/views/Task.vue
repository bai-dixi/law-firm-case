<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-select v-model="query.caseId" placeholder="按案件筛选" clearable filterable style="width: 240px"
                 @change="loadData">
        <el-option v-for="c in cases" :key="c.id" :label="c.caseName" :value="c.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="loadData">
        <el-option label="待办" value="待办" />
        <el-option label="已完成" value="已完成" />
      </el-select>
      <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" placeholder="按日期筛选"
                      style="width: 160px" @change="loadData" />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <div class="flex-spacer"></div>
      <el-button type="success" @click="openEdit()"><el-icon><Plus /></el-icon>新增任务</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="taskDate" label="日期" width="110" />
      <el-table-column prop="title" label="任务标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="caseId" label="关联案件" width="80">
        <template #default="{ row }">{{ row.caseId ? `#${row.caseId}` : '-' }}</template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="220" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === '已完成' ? 'success' : 'warning'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link :type="row.status === '已完成' ? 'info' : 'success'" @click="toggle(row)">
            {{ row.status === '已完成' ? '标记待办' : '完成' }}
          </el-button>
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" background layout="total, prev, pager, next"
                   :total="total" v-model:current-page="query.pageNum"
                   v-model:page-size="query.pageSize" @change="loadData" />
  </el-card>

  <el-dialog v-model="editVisible" :title="form.id ? '编辑任务' : '新增任务'" width="480px" @closed="resetForm">
    <el-form :model="form" label-width="80px">
      <el-form-item label="任务标题" required>
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="任务日期">
        <el-date-picker v-model="form.taskDate" type="date" value-format="YYYY-MM-DD"
                        style="width: 100%" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="关联案件">
        <el-select v-model="form.caseId" clearable filterable style="width: 100%" placeholder="可不关联">
          <el-option v-for="c in cases" :key="c.id" :label="c.caseName" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="任务内容">
        <el-input v-model="form.content" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editVisible = false">取消</el-button>
      <el-button type="primary" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageCase, pageTask, addTask, updateTask, toggleTask, deleteTask } from '../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const cases = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, caseId: null, status: '', date: '' })
const editVisible = ref(false)
const form = ref({})

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageTask(query)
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

const resetForm = () => {
  form.value = { id: null, title: '', content: '', taskDate: '', caseId: null, status: '待办' }
}

const openEdit = (row) => {
  resetForm()
  if (row) {
    form.value = { ...row }
  }
  editVisible.value = true
}

const submit = async () => {
  if (!form.value.title) return ElMessage.warning('请填写任务标题')
  if (form.value.id) {
    await updateTask(form.value)
  } else {
    await addTask(form.value)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  loadData()
}

const toggle = async (row) => {
  await toggleTask(row.id)
  loadData()
}

const remove = (row) => {
  ElMessageBox.confirm(`确定删除任务「${row.title}」吗？`, '警告', { type: 'warning' })
    .then(async () => {
      await deleteTask(row.id)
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
  margin-bottom: 16px;
  align-items: center;
}
.flex-spacer { flex: 1; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>

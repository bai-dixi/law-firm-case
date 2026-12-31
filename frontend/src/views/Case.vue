<template>
  <el-card shadow="never">
    <!-- 搜索栏 -->
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="搜索案号 / 案件名称" clearable style="width: 240px"
                @keyup.enter="loadData" @clear="loadData" />
      <el-select v-model="query.status" placeholder="案件状态" clearable style="width: 140px"
                 @change="loadData">
        <el-option v-for="s in statuses" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <div class="flex-spacer"></div>
      <el-button type="success" @click="openEdit()">
        <el-icon><Plus /></el-icon>新增案件
      </el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="caseNo" label="案号" width="140" />
      <el-table-column prop="caseName" label="案件名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="caseType" label="类型" width="80" />
      <el-table-column prop="clientName" label="客户" width="100" />
      <el-table-column prop="lawyerName" label="承办律师" width="100" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)" disable-transitions>{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="court" label="受理法院" min-width="150" show-overflow-tooltip />
      <el-table-column prop="openDate" label="立案日期" width="110" />
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button link type="warning" @click="openEdit(row)">编辑</el-button>
          <el-dropdown v-if="canAdvance(row.status)" @command="(s) => changeStatus(row, s)" style="margin-left: 8px">
            <el-button link type="success">状态流转<el-icon><ArrowDown /></el-icon></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="s in nextStatuses(row.status)" :key="s" :command="s">{{ s }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination class="pager" background layout="total, prev, pager, next, sizes"
                   :total="total" v-model:current-page="query.pageNum"
                   v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
                   @change="loadData" />
  </el-card>

  <!-- 新增/编辑对话框 -->
  <el-dialog v-model="editVisible" :title="form.id ? '编辑案件' : '新增案件'" width="560px"
             @closed="resetForm">
    <el-form :model="form" label-width="90px">
      <el-form-item label="案件名称" required>
        <el-input v-model="form.caseName" placeholder="如：张三诉李四合同纠纷案" />
      </el-form-item>
      <el-form-item label="案号">
        <el-input v-model="form.caseNo" placeholder="留空自动生成" />
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="案件类型">
            <el-select v-model="form.caseType" style="width: 100%">
              <el-option v-for="t in ['民事', '刑事', '行政', '经济', '其他']" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="案件状态">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="s in statuses" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="客户">
            <el-select v-model="form.clientId" filterable style="width: 100%" placeholder="选择客户">
              <el-option v-for="c in clients" :key="c.id" :label="c.name + (c.phone ? '（' + c.phone + '）' : '')" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="承办律师">
            <el-select v-model="form.lawyerId" filterable style="width: 100%" placeholder="选择律师">
              <el-option v-for="l in lawyers" :key="l.id" :label="l.name" :value="l.id" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="受理法院">
        <el-input v-model="form.court" />
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="立案日期">
            <el-date-picker v-model="form.openDate" type="date" value-format="YYYY-MM-DD"
                            style="width: 100%" placeholder="选择日期" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="结案日期">
            <el-date-picker v-model="form.closeDate" type="date" value-format="YYYY-MM-DD"
                            style="width: 100%" placeholder="选择日期" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="案件描述">
        <el-input v-model="form.description" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editVisible = false">取消</el-button>
      <el-button type="primary" @click="submit">保存</el-button>
    </template>
  </el-dialog>

  <!-- 详情对话框 -->
  <el-dialog v-model="detailVisible" title="案件详情" width="560px">
    <el-descriptions :column="2" border v-if="detail.id">
      <el-descriptions-item label="案号">{{ detail.caseNo }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="statusTag(detail.status)">{{ detail.status }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="案件名称" :span="2">{{ detail.caseName }}</el-descriptions-item>
      <el-descriptions-item label="案件类型">{{ detail.caseType }}</el-descriptions-item>
      <el-descriptions-item label="受理法院">{{ detail.court || '-' }}</el-descriptions-item>
      <el-descriptions-item label="客户">{{ detail.clientName }}</el-descriptions-item>
      <el-descriptions-item label="承办律师">{{ detail.lawyerName }}</el-descriptions-item>
      <el-descriptions-item label="立案日期">{{ detail.openDate || '-' }}</el-descriptions-item>
      <el-descriptions-item label="结案日期">{{ detail.closeDate || '-' }}</el-descriptions-item>
      <el-descriptions-item label="案件描述" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
      <el-descriptions-item label="更新时间">{{ formatTime(detail.updateTime) }}</el-descriptions-item>
    </el-descriptions>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageCase, getCase, addCase, updateCase, deleteCase, changeCaseStatus,
  listAllClient, listActiveLawyer
} from '../api'

const STATUS_FLOW = ['待立案', '已立案', '审理中', '已结案', '已归档']
const STATUS_COLORS = {
  '待立案': 'info', '已立案': 'primary', '审理中': 'warning', '已结案': 'success', '已归档': 'info'
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
const statuses = ref(STATUS_FLOW)
const clients = ref([])
const lawyers = ref([])

const editVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const form = ref({})

const statusTag = (s) => STATUS_COLORS[s] || 'info'
const canAdvance = (s) => STATUS_FLOW.indexOf(s) < STATUS_FLOW.length - 1
const nextStatuses = (s) => STATUS_FLOW.slice(STATUS_FLOW.indexOf(s) + 1)
const formatTime = (t) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageCase(query)
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  clients.value = await listAllClient()
  lawyers.value = await listActiveLawyer()
}

const resetForm = () => {
  form.value = {
    id: null, caseNo: '', caseName: '', caseType: '民事', status: '待立案',
    clientId: null, lawyerId: null, court: '', openDate: '', closeDate: '', description: ''
  }
}

const openEdit = (row) => {
  resetForm()
  if (row) {
    form.value = {
      id: row.id, caseNo: row.caseNo, caseName: row.caseName, caseType: row.caseType,
      status: row.status, clientId: row.clientId, lawyerId: row.lawyerId,
      court: row.court, openDate: row.openDate, closeDate: row.closeDate,
      description: row.description
    }
  }
  editVisible.value = true
}

const submit = async () => {
  if (!form.value.caseName) return ElMessage.warning('请填写案件名称')
  if (form.value.id) {
    await updateCase(form.value)
  } else {
    await addCase(form.value)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  loadData()
}

const openDetail = async (row) => {
  detail.value = await getCase(row.id)
  detailVisible.value = true
}

const changeStatus = async (row, status) => {
  await changeCaseStatus(row.id, status)
  ElMessage.success(`已流转为「${status}」`)
  loadData()
}

const remove = (row) => {
  ElMessageBox.confirm(`确定删除案件「${row.caseName}」吗？相关文档、费用记录请一并清理。`, '警告', { type: 'warning' })
    .then(async () => {
      await deleteCase(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => {
  loadData()
  loadOptions()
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

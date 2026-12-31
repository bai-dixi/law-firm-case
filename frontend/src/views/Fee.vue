<template>
  <div>
    <!-- 汇总卡片 -->
    <el-row :gutter="16" style="margin-bottom: 16px">
      <el-col :span="8">
        <el-card shadow="hover" class="sum-card">
          <div class="sum-value" style="color: #67C23A">¥{{ summary.income || '0.00' }}</div>
          <div class="sum-label">总收入</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="sum-card">
          <div class="sum-value" style="color: #F56C6C">¥{{ summary.expense || '0.00' }}</div>
          <div class="sum-label">总支出</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="sum-card">
          <div class="sum-value" style="color: #409EFF">¥{{ summary.net || '0.00' }}</div>
          <div class="sum-label">净收入</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <div class="toolbar">
        <el-select v-model="query.caseId" placeholder="按案件筛选" clearable filterable style="width: 260px"
                   @change="loadData">
          <el-option v-for="c in cases" :key="c.id" :label="c.caseName" :value="c.id" />
        </el-select>
        <el-select v-model="query.feeType" placeholder="收支类型" clearable style="width: 120px" @change="loadData">
          <el-option label="收入" value="收入" />
          <el-option label="支出" value="支出" />
        </el-select>
        <div class="flex-spacer"></div>
        <el-button type="success" @click="openEdit()"><el-icon><Plus /></el-icon>新增费用</el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe border>
        <el-table-column prop="caseName" label="案件" min-width="180" show-overflow-tooltip />
        <el-table-column prop="feeName" label="费用名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="feeType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.feeType === '收入' ? 'success' : 'danger'">{{ row.feeType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额(元)" width="120" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.feeType === '收入' ? '#67C23A' : '#F56C6C', fontWeight: 600 }">
              {{ row.feeType === '收入' ? '+' : '-' }}{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="payDate" label="发生日期" width="110" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" background layout="total, prev, pager, next"
                     :total="total" v-model:current-page="query.pageNum"
                     v-model:page-size="query.pageSize" @change="loadData" />
    </el-card>
  </div>

  <el-dialog v-model="editVisible" :title="form.id ? '编辑费用' : '新增费用'" width="480px" @closed="resetForm">
    <el-form :model="form" label-width="90px">
      <el-form-item label="案件" required>
        <el-select v-model="form.caseId" filterable style="width: 100%" placeholder="选择案件">
          <el-option v-for="c in cases" :key="c.id" :label="c.caseName" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="费用名称">
        <el-input v-model="form.feeName" placeholder="如：代理费、差旅费" />
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="类型">
            <el-radio-group v-model="form.feeType">
              <el-radio value="收入">收入</el-radio>
              <el-radio value="支出">支出</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="金额(元)">
            <el-input-number v-model="form.amount" :min="0" :precision="2" :step="1000"
                             style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="发生日期">
        <el-date-picker v-model="form.payDate" type="date" value-format="YYYY-MM-DD"
                        style="width: 100%" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" />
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
import { pageCase, pageFee, feeSummary, addFee, updateFee, deleteFee } from '../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const cases = ref([])
const summary = ref({})
const query = reactive({ pageNum: 1, pageSize: 10, caseId: null, feeType: '' })
const editVisible = ref(false)
const form = ref({})

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageFee(query)
    list.value = res.records
    total.value = res.total
    summary.value = await feeSummary({ caseId: query.caseId || undefined })
  } finally {
    loading.value = false
  }
}

const loadCases = async () => {
  const res = await pageCase({ pageNum: 1, pageSize: 100 })
  cases.value = res.records
}

const resetForm = () => {
  form.value = { id: null, caseId: null, feeName: '', feeType: '收入', amount: 0, payDate: '', remark: '' }
}

const openEdit = (row) => {
  resetForm()
  if (row) {
    form.value = { ...row }
  }
  editVisible.value = true
}

const submit = async () => {
  if (!form.value.caseId) return ElMessage.warning('请选择案件')
  if (form.value.amount == null || form.value.amount <= 0) return ElMessage.warning('金额必须大于 0')
  if (form.value.id) {
    await updateFee(form.value)
  } else {
    await addFee(form.value)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  loadData()
}

const remove = (row) => {
  ElMessageBox.confirm('确定删除该费用记录吗？', '警告', { type: 'warning' })
    .then(async () => {
      await deleteFee(row.id)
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
.sum-card { text-align: center; }
.sum-value { font-size: 28px; font-weight: 700; }
.sum-label { margin-top: 6px; color: #909399; font-size: 13px; }
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
  align-items: center;
}
.flex-spacer { flex: 1; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>

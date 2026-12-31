<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="搜索姓名 / 手机号 / 证件号" clearable
                style="width: 260px" @keyup.enter="loadData" @clear="loadData" />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <div class="flex-spacer"></div>
      <el-button type="success" @click="openEdit()"><el-icon><Plus /></el-icon>新增客户</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />
      <el-table-column prop="idCard" label="证件号" width="180" show-overflow-tooltip />
      <el-table-column prop="source" label="来源" width="100" />
      <el-table-column prop="address" label="地址" min-width="160" show-overflow-tooltip />
      <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" background layout="total, prev, pager, next, sizes"
                   :total="total" v-model:current-page="query.pageNum"
                   v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
                   @change="loadData" />
  </el-card>

  <el-dialog v-model="editVisible" :title="form.id ? '编辑客户' : '新增客户'" width="520px" @closed="resetForm">
    <el-form :model="form" label-width="80px">
      <el-row>
        <el-col :span="12">
          <el-form-item label="姓名" required>
            <el-input v-model="form.name" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别">
            <el-radio-group v-model="form.gender">
              <el-radio value="男">男</el-radio>
              <el-radio value="女">女</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="手机号">
            <el-input v-model="form.phone" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱">
            <el-input v-model="form.email" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="证件号">
        <el-input v-model="form.idCard" />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address" />
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="客户来源">
            <el-input v-model="form.source" placeholder="如：朋友介绍" />
          </el-form-item>
        </el-col>
      </el-row>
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
import { pageClient, addClient, updateClient, deleteClient } from '../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const editVisible = ref(false)
const form = ref({})

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageClient(query)
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.value = { id: null, name: '', gender: '男', phone: '', email: '', idCard: '', address: '', source: '', remark: '' }
}

const openEdit = (row) => {
  resetForm()
  if (row) {
    form.value = { ...row }
  }
  editVisible.value = true
}

const submit = async () => {
  if (!form.value.name) return ElMessage.warning('请填写姓名')
  if (form.value.id) {
    await updateClient(form.value)
  } else {
    await addClient(form.value)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  loadData()
}

const remove = (row) => {
  ElMessageBox.confirm(`确定删除客户「${row.name}」吗？`, '警告', { type: 'warning' })
    .then(async () => {
      await deleteClient(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(loadData)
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

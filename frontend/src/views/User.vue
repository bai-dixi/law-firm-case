<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="搜索用户名 / 姓名 / 手机号" clearable
                style="width: 260px" @keyup.enter="loadData" @clear="loadData" />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <div class="flex-spacer"></div>
      <el-button type="success" @click="openEdit()"><el-icon><Plus /></el-icon>新增用户</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="username" label="用户名" width="140" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="role" label="角色" width="120">
        <template #default="{ row }">
          <el-tag :type="roleTag(row.role)">{{ roleName(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="createTime" label="创建时间" width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
          <el-button link type="danger" :disabled="row.username === 'admin'" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" background layout="total, prev, pager, next"
                   :total="total" v-model:current-page="query.pageNum"
                   v-model:page-size="query.pageSize" @change="loadData" />
  </el-card>

  <el-dialog v-model="editVisible" :title="form.id ? '编辑用户' : '新增用户'" width="460px" @closed="resetForm">
    <el-form :model="form" label-width="80px">
      <el-form-item label="用户名" required>
        <el-input v-model="form.username" :disabled="!!form.id" />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.realName" />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="form.role" style="width: 100%">
          <el-option label="管理员" value="ADMIN" />
          <el-option label="律师" value="LAWYER" />
          <el-option label="助理" value="CLERK" />
        </el-select>
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item v-if="!form.id" label="初始密码">
        <el-input v-model="form.password" placeholder="留空默认为 123456" show-password />
      </el-form-item>
      <el-form-item v-else label="重置密码">
        <el-input v-model="form.password" placeholder="留空表示不修改密码" show-password />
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
import { pageUser, addUser, updateUser, deleteUser, resetUserPassword } from '../api'

const ROLE_NAMES = { ADMIN: '管理员', LAWYER: '律师', CLERK: '助理' }
const ROLE_COLORS = { ADMIN: 'danger', LAWYER: 'primary', CLERK: 'info' }

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const editVisible = ref(false)
const form = ref({})

const roleName = (r) => ROLE_NAMES[r] || r
const roleTag = (r) => ROLE_COLORS[r] || 'info'
const formatTime = (t) => t ? t.replace('T', ' ').substring(0, 16) : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageUser(query)
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.value = { id: null, username: '', realName: '', role: 'CLERK', phone: '', password: '' }
}

const openEdit = (row) => {
  resetForm()
  if (row) {
    form.value = { id: row.id, username: row.username, realName: row.realName, role: row.role, phone: row.phone, password: '' }
  }
  editVisible.value = true
}

const submit = async () => {
  if (!form.value.username) return ElMessage.warning('请填写用户名')
  if (form.value.id) {
    await updateUser(form.value)
  } else {
    await addUser(form.value)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  loadData()
}

const resetPwd = (row) => {
  ElMessageBox.confirm(`确定将「${row.username}」的密码重置为 123456 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await resetUserPassword(row.id)
      ElMessage.success('已重置为 123456')
    })
    .catch(() => {})
}

const remove = (row) => {
  ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '警告', { type: 'warning' })
    .then(async () => {
      await deleteUser(row.id)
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

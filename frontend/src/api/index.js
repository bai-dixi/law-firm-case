import request from './request'
import axios from 'axios'

// 文件下载（blob，绕过业务拦截器）
export const downloadDocument = (id) =>
  axios.get(`/api/document/download/${id}`, {
    responseType: 'blob',
    headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
  })

// 认证
export const login = (data) => request.post('/auth/login', data)
export const getMyInfo = () => request.get('/auth/info')
export const changePassword = (data) => request.post('/auth/change-password', data)

// 仪表盘
export const getDashboard = () => request.get('/dashboard/summary')

// 用户管理
export const pageUser = (params) => request.get('/user/page', { params })
export const addUser = (data) => request.post('/user', data)
export const updateUser = (data) => request.put('/user', data)
export const deleteUser = (id) => request.delete(`/user/${id}`)
export const resetUserPassword = (id) => request.post(`/user/${id}/reset-password`)

// 律师管理
export const pageLawyer = (params) => request.get('/lawyer/page', { params })
export const listActiveLawyer = () => request.get('/lawyer/active')
export const addLawyer = (data) => request.post('/lawyer', data)
export const updateLawyer = (data) => request.put('/lawyer', data)
export const deleteLawyer = (id) => request.delete(`/lawyer/${id}`)

// 客户管理
export const pageClient = (params) => request.get('/client/page', { params })
export const listAllClient = () => request.get('/client/list')
export const addClient = (data) => request.post('/client', data)
export const updateClient = (data) => request.put('/client', data)
export const deleteClient = (id) => request.delete(`/client/${id}`)

// 案件管理
export const pageCase = (params) => request.get('/case/page', { params })
export const getCase = (id) => request.get(`/case/${id}`)
export const addCase = (data) => request.post('/case', data)
export const updateCase = (data) => request.put('/case', data)
export const changeCaseStatus = (id, status) => request.put(`/case/${id}/status`, { status })
export const deleteCase = (id) => request.delete(`/case/${id}`)
export const getCaseStatuses = () => request.get('/case/statuses')

// 文档管理
export const uploadDocument = (formData) => request.post('/document/upload', formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
export const pageDocument = (params) => request.get('/document/page', { params })
export const deleteDocument = (id) => request.delete(`/document/${id}`)

// 任务管理
export const pageTask = (params) => request.get('/task/page', { params })
export const todayTasks = () => request.get('/task/today')
export const addTask = (data) => request.post('/task', data)
export const updateTask = (data) => request.put('/task', data)
export const toggleTask = (id) => request.put(`/task/${id}/toggle`)
export const deleteTask = (id) => request.delete(`/task/${id}`)

// 费用管理
export const pageFee = (params) => request.get('/fee/page', { params })
export const feeSummary = (params) => request.get('/fee/summary', { params })
export const addFee = (data) => request.post('/fee', data)
export const updateFee = (data) => request.put('/fee', data)
export const deleteFee = (id) => request.delete(`/fee/${id}`)

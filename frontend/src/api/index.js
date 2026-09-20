import request from './request'

// 认证
export const login = data => request.post('/auth/login', data)
export const getInfo = () => request.get('/auth/info')

// 科室
export const deptPage = params => request.get('/department/page', { params })
export const deptList = () => request.get('/department/list')
export const deptSave = data => request.post('/department', data)
export const deptUpdate = data => request.put('/department', data)
export const deptDelete = id => request.delete(`/department/${id}`)

// 医生
export const doctorPage = params => request.get('/doctor/page', { params })
export const doctorList = params => request.get('/doctor/list', { params })
export const doctorGet = id => request.get(`/doctor/${id}`)
export const doctorSave = data => request.post('/doctor', data)
export const doctorUpdate = data => request.put('/doctor', data)
export const doctorDelete = id => request.delete(`/doctor/${id}`)

// 排班
export const schedulePage = params => request.get('/schedule/page', { params })
export const scheduleList = params => request.get('/schedule/list', { params })
export const scheduleSave = data => request.post('/schedule', data)
export const scheduleUpdate = data => request.put('/schedule', data)
export const scheduleBatch = data => request.post('/schedule/batch', data)
export const scheduleStatus = (id, status) => request.put(`/schedule/${id}/status`, { status })
export const scheduleDelete = id => request.delete(`/schedule/${id}`)

// 挂号
export const appointmentBook = data => request.post('/appointment/book', data)
export const appointmentMy = params => request.get('/appointment/my', { params })
export const appointmentPage = params => request.get('/appointment/page', { params })
export const appointmentToday = params => request.get('/appointment/today', { params })
export const appointmentCancel = id => request.put(`/appointment/${id}/cancel`)
export const appointmentStatus = (id, status) => request.put(`/appointment/${id}/status`, { status })

// 病历
export const recordSave = data => request.post('/record', data)
export const recordPage = params => request.get('/record/page', { params })
export const recordMy = params => request.get('/record/my', { params })
export const recordGet = id => request.get(`/record/${id}`)

// 处方
export const rxCreate = data => request.post('/prescription', data)
export const rxPage = params => request.get('/prescription/page', { params })
export const rxDetail = id => request.get(`/prescription/${id}`)
export const rxPay = id => request.put(`/prescription/${id}/pay`)
export const rxRefund = id => request.put(`/prescription/${id}/refund`)
export const paymentPage = params => request.get('/prescription/payment/page', { params })

// 药品
export const drugPage = params => request.get('/drug/page', { params })
export const drugList = () => request.get('/drug/list')
export const drugSave = data => request.post('/drug', data)
export const drugUpdate = data => request.put('/drug', data)
export const drugDelete = id => request.delete(`/drug/${id}`)

// 统计
export const statsDashboard = () => request.get('/stats/dashboard')
export const statsCharts = () => request.get('/stats/charts')

// 上传
export const uploadAvatar = data => request.post('/upload/avatar', data)

// 导出
export const exportAppointments = () => request.get('/export/appointments', { responseType: 'blob' })
export const exportDrugs = () => request.get('/export/drugs', { responseType: 'blob' })

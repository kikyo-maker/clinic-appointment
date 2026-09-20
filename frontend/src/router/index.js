import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台', roles: ['ADMIN', 'DOCTOR'] } },
      // 患者
      { path: 'appointment', name: 'Appointment', component: () => import('../views/AppointmentBooking.vue'), meta: { title: '预约挂号', roles: ['PATIENT'] } },
      { path: 'my-appointments', name: 'MyAppointments', component: () => import('../views/MyAppointments.vue'), meta: { title: '我的挂号', roles: ['PATIENT'] } },
      { path: 'my-records', name: 'MyRecords', component: () => import('../views/MyRecords.vue'), meta: { title: '我的病历', roles: ['PATIENT'] } },
      // 医生
      { path: 'doctor-schedule', name: 'DoctorSchedule', component: () => import('../views/ScheduleCalendar.vue'), meta: { title: '我的排班', roles: ['DOCTOR'] } },
      { path: 'today-patients', name: 'TodayPatients', component: () => import('../views/TodayPatients.vue'), meta: { title: '今日患者', roles: ['DOCTOR'] } },
      { path: 'write-record', name: 'WriteRecord', component: () => import('../views/WriteRecord.vue'), meta: { title: '写病历', roles: ['DOCTOR'] } },
      { path: 'prescription', name: 'Prescription', component: () => import('../views/PrescriptionManage.vue'), meta: { title: '处方与收费', roles: ['DOCTOR', 'ADMIN'] } },
      // 管理员
      { path: 'department', name: 'Department', component: () => import('../views/DepartmentManage.vue'), meta: { title: '科室管理', roles: ['ADMIN'] } },
      { path: 'doctor', name: 'Doctor', component: () => import('../views/DoctorManage.vue'), meta: { title: '医生管理', roles: ['ADMIN'] } },
      { path: 'schedule', name: 'Schedule', component: () => import('../views/ScheduleManage.vue'), meta: { title: '排班管理', roles: ['ADMIN'] } },
      { path: 'appointments', name: 'Appointments', component: () => import('../views/AppointmentManage.vue'), meta: { title: '挂号管理', roles: ['ADMIN'] } },
      { path: 'records', name: 'Records', component: () => import('../views/RecordManage.vue'), meta: { title: '病历管理', roles: ['ADMIN'] } },
      { path: 'drug', name: 'Drug', component: () => import('../views/DrugManage.vue'), meta: { title: '药品管理', roles: ['ADMIN'] } },
      { path: 'payment', name: 'Payment', component: () => import('../views/PaymentManage.vue'), meta: { title: '缴费记录', roles: ['ADMIN'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

const defaultHome = role => {
  if (role === 'PATIENT') return '/appointment'
  return '/dashboard'
}

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const info = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (to.path === '/login') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  if (to.meta && to.meta.roles && !to.meta.roles.includes(info.role)) {
    next(defaultHome(info.role))
    return
  }
  next()
})

export default router

<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="brand">
        <div class="logo">
          <el-icon :size="22"><FirstAidKit /></el-icon>
        </div>
        <span class="title">门诊预约挂号系统</span>
      </div>
      <el-menu :default-active="activeMenu" mode="horizontal" :ellipsis="false" class="nav" router>
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
      <div class="user">
        <el-dropdown @command="onCommand">
          <span class="user-inner">
            <el-avatar :size="32" class="avatar">{{ avatarText }}</el-avatar>
            <span class="name">{{ userInfo.realName }}</span>
            <el-tag size="small" class="role-tag">{{ roleText }}</el-tag>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item disabled>{{ userInfo.username }}</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const role = computed(() => userStore.role)

const menuDefs = {
  PATIENT: [
    { path: '/appointment', title: '预约挂号', icon: 'Calendar' },
    { path: '/my-appointments', title: '我的挂号', icon: 'Tickets' },
    { path: '/my-records', title: '我的病历', icon: 'Document' }
  ],
  DOCTOR: [
    { path: '/dashboard', title: '工作台', icon: 'DataLine' },
    { path: '/doctor-schedule', title: '我的排班', icon: 'Timer' },
    { path: '/today-patients', title: '今日患者', icon: 'User' },
    { path: '/write-record', title: '写病历', icon: 'EditPen' },
    { path: '/prescription', title: '开处方', icon: 'MedicineBox' }
  ],
  ADMIN: [
    { path: '/dashboard', title: '工作台', icon: 'DataLine' },
    { path: '/department', title: '科室管理', icon: 'OfficeBuilding' },
    { path: '/doctor', title: '医生管理', icon: 'UserFilled' },
    { path: '/schedule', title: '排班管理', icon: 'Timer' },
    { path: '/appointments', title: '挂号管理', icon: 'Tickets' },
    { path: '/records', title: '病历管理', icon: 'Document' },
    { path: '/prescription', title: '处方与收费', icon: 'MedicineBox' },
    { path: '/drug', title: '药品管理', icon: 'Box' },
    { path: '/payment', title: '缴费记录', icon: 'Money' }
  ]
}

const menus = computed(() => menuDefs[role.value] || [])
const activeMenu = computed(() => route.path)
const roleText = computed(() => ({ ADMIN: '管理员', DOCTOR: '医生', PATIENT: '患者' }[role.value] || role.value))
const avatarText = computed(() => (userInfo.value.realName || '医').slice(0, 1))

function onCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.header {
  display: flex;
  align-items: center;
  background: #ffffff;
  box-shadow: 0 2px 12px rgba(13, 148, 136, 0.08);
  padding: 0 24px;
  height: 60px;
  position: relative;
  z-index: 10;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-right: 30px;
  white-space: nowrap;
}
.logo {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #0d9488, #14b8a6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.title {
  font-size: 19px;
  font-weight: 700;
  color: #0d9488;
  letter-spacing: 1px;
}
.nav {
  flex: 1;
  border-bottom: none;
  --el-menu-hover-bg-color: #ecfdf5;
  --el-menu-active-color: #0d9488;
}
.nav :deep(.el-menu-item.is-active) {
  color: #0d9488;
  border-bottom: 2px solid #0d9488;
  font-weight: 600;
}
.user {
  margin-left: auto;
}
.user-inner {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.avatar {
  background: #0d9488;
  color: #fff;
  font-weight: 600;
}
.name {
  font-size: 14px;
  color: #333;
}
.role-tag {
  background: #ecfdf5;
  color: #0d9488;
  border: none;
}
.main {
  background: #f0f9f8;
  padding: 20px;
  overflow: auto;
}
</style>

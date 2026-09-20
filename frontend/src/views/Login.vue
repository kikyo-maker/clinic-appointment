<template>
  <div class="login-page">
    <div class="bg-circle c1"></div>
    <div class="bg-circle c2"></div>
    <div class="login-card">
      <div class="card-head">
        <div class="logo">
          <el-icon :size="34"><FirstAidKit /></el-icon>
        </div>
        <h1>门诊预约挂号系统</h1>
        <p>智慧门诊 · 便捷就医 · 温暖服务</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" size="large" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="'User'" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="'Lock'" show-password />
        </el-form-item>
        <el-button type="primary" class="login-btn" :loading="loading" @click="submit">登 录</el-button>
      </el-form>
      <div class="demo-accounts">
        <div class="demo-title">测试账号（密码均为 123456）</div>
        <div class="demo-list">
          <span class="demo" @click="fill('admin')">管理员 admin</span>
          <span class="demo" @click="fill('doctor01')">医生 doctor01</span>
          <span class="demo" @click="fill('patient01')">患者 patient01</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username) {
  form.username = username
  form.password = '123456'
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await login(form)
    userStore.setLogin(res.data.token, res.data.userInfo)
    ElMessage.success('登录成功')
    const home = res.data.userInfo.role === 'PATIENT' ? '/appointment' : '/dashboard'
    router.push(home)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0d9488 0%, #14b8a6 45%, #e0f7f4 100%);
  position: relative;
  overflow: hidden;
}
.bg-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
}
.c1 {
  width: 420px;
  height: 420px;
  top: -120px;
  right: -80px;
}
.c2 {
  width: 300px;
  height: 300px;
  bottom: -90px;
  left: -60px;
}
.login-card {
  width: 420px;
  background: #fff;
  border-radius: 24px;
  padding: 44px 40px 30px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.16);
  position: relative;
  z-index: 2;
}
.card-head {
  text-align: center;
  margin-bottom: 30px;
}
.logo {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  border-radius: 18px;
  background: linear-gradient(135deg, #0d9488, #14b8a6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(13, 148, 136, 0.35);
}
h1 {
  font-size: 24px;
  color: #0d9488;
  margin-bottom: 6px;
}
p {
  font-size: 13px;
  color: #94a3b8;
}
.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #0d9488, #14b8a6);
  border: none;
  margin-top: 6px;
}
.demo-accounts {
  margin-top: 26px;
  border-top: 1px dashed #e2e8f0;
  padding-top: 18px;
}
.demo-title {
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 10px;
}
.demo-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.demo {
  font-size: 12px;
  color: #0d9488;
  background: #ecfdf5;
  border: 1px solid #99f6e4;
  padding: 5px 10px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
}
.demo:hover {
  background: #d1fae5;
}
</style>

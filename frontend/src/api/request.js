import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

request.interceptors.response.use(
  response => {
    // 文件流直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code === 200) {
      return res
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg || '请求失败'))
  },
  error => {
    const res = error.response && error.response.data
    const code = res && res.code
    const msg = (res && res.msg) || error.message || '网络错误'
    const url = (error.config && error.config.url) || ''
    if (code === 401) {
      if (url.includes('/auth/login')) {
        // 登录接口失败：只提示，不清 token、不跳转
        ElMessage.error(msg || '用户名或密码错误')
      } else {
        // token 失效：清 token 并跳登录页
        ElMessage.error(msg || '登录已过期，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/login')
      }
      return Promise.reject(error)
    }
    if (code === 403) {
      ElMessage.error(msg || '无权限访问')
      return Promise.reject(error)
    }
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default request

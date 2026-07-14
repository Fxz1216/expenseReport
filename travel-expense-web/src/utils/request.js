import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api/travel',
  timeout: 15000
})

request.interceptors.response.use(
  (response) => {
    const result = response.data
    if (!result || result.code !== 200) {
      if (result?.code === 409) {
        ElMessage.warning('数据已被他人修改，请刷新页面后重试')
      } else {
        ElMessage.error(result?.message || '请求失败')
      }
      return Promise.reject(result)
    }
    return result.data
  },
  (error) => {
    ElMessage.error(error?.response?.data?.message || error.message || '网络异常')
    return Promise.reject(error)
  }
)

export default request

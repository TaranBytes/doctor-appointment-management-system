import axios from 'axios'

const api = axios.create({
  // In dev, use Vite proxy with relative paths to avoid CORS issues.
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
})

export function setAuthToken(token) {
  if (token) {
    api.defaults.headers.common.Authorization = `Bearer ${token}`
    return
  }
  delete api.defaults.headers.common.Authorization
}

export default api

import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api, { setAuthToken } from '../api/client'
import AuthContext from './AuthContextObject'

function toMessage(error, fallback) {
  return error?.response?.data?.message || fallback
}

export function AuthProvider({ children }) {
  const navigate = useNavigate()
  const [token, setToken] = useState(() => localStorage.getItem('token') || '')
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('user')
    return raw ? JSON.parse(raw) : null
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    setAuthToken(token)
  }, [token])

  async function register(payload) {
    setLoading(true)
    setError('')
    try {
      const { data } = await api.post('/user/api/auth/register', payload)
      const authToken = data?.token || ''
      setToken(authToken)
      localStorage.setItem('token', authToken)
      const profile = { email: payload.email, role: payload.role, userId: data?.userId || 1 }
      setUser(profile)
      localStorage.setItem('user', JSON.stringify(profile))
      navigate('/doctors')
    } catch (err) {
      setError(toMessage(err, 'Registration failed'))
    } finally {
      setLoading(false)
    }
  }

  async function login(payload) {
    setLoading(true)
    setError('')
    try {
      const { data } = await api.post('/user/api/auth/login', payload)
      const authToken = data?.token || ''
      setToken(authToken)
      localStorage.setItem('token', authToken)
      const profile = {
        email: payload.email,
        role: data?.role || 'PATIENT',
        userId: data?.userId || 1,
      }
      setUser(profile)
      localStorage.setItem('user', JSON.stringify(profile))
      navigate('/doctors')
    } catch (err) {
      setError(toMessage(err, 'Login failed'))
    } finally {
      setLoading(false)
    }
  }

  function logout() {
    setToken('')
    setUser(null)
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setAuthToken('')
    navigate('/auth')
  }

  const value = {
    token,
    user,
    loading,
    error,
    register,
    login,
    logout,
    isAuthenticated: Boolean(token),
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}


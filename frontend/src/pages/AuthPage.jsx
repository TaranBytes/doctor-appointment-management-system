import { useState } from 'react'
import useAuth from '../context/useAuth'

export default function AuthPage() {
  const { register, login, loading, error } = useAuth()
  const [name, setName] = useState('Demo User')
  const [email, setEmail] = useState('demo@test.com')
  const [password, setPassword] = useState('pass123')

  return (
    <section className="card auth-card">
      <h2>Welcome</h2>
      <p className="muted">Register or login to manage appointments.</p>
      <div className="form-grid">
        <label htmlFor="name">Name</label>
        <input id="name" value={name} onChange={(e) => setName(e.target.value)} />

        <label htmlFor="email">Email</label>
        <input id="email" value={email} onChange={(e) => setEmail(e.target.value)} />

        <label htmlFor="password">Password</label>
        <input
          id="password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />
      </div>
      <div className="button-row">
        <button
          type="button"
          onClick={() => register({ name, email, password, role: 'PATIENT' })}
          disabled={loading}
        >
          Register
        </button>
        <button type="button" className="secondary-btn" onClick={() => login({ email, password })} disabled={loading}>
          Login
        </button>
      </div>
      {error ? <p className="error-text">{error}</p> : null}
    </section>
  )
}

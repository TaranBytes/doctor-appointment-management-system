import { NavLink, Outlet } from 'react-router-dom'
import useAuth from '../context/useAuth'

function navClass({ isActive }) {
  return isActive ? 'nav-link active' : 'nav-link'
}

export default function Layout() {
  const { logout, user } = useAuth()

  return (
    <div className="app-shell">
      <header className="topbar">
        <h1>Doctor Appointment Frontend</h1>
        <div className="topbar-right">
          <span className="user-label">{user?.email || 'Unknown user'}</span>
          <button type="button" className="secondary-btn" onClick={logout}>
            Logout
          </button>
        </div>
      </header>
      <nav className="nav">
        <NavLink to="/doctors" className={navClass}>
          Doctors
        </NavLink>
        <NavLink to="/appointments" className={navClass}>
          Appointments
        </NavLink>
        <NavLink to="/records" className={navClass}>
          Medical Records
        </NavLink>
      </nav>
      <main className="page">
        <Outlet />
      </main>
    </div>
  )
}

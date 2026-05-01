import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import RequireAuth from './components/RequireAuth'
import { AuthProvider } from './context/AuthContext'
import AppointmentsPage from './pages/AppointmentsPage'
import AuthPage from './pages/AuthPage'
import DoctorsPage from './pages/DoctorsPage'
import MedicalRecordsPage from './pages/NotificationsPage'

function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/auth" element={<AuthPage />} />
        <Route
          path="/"
          element={
            <RequireAuth>
              <Layout />
            </RequireAuth>
          }
        >
          <Route index element={<Navigate to="/doctors" replace />} />
          <Route path="doctors" element={<DoctorsPage />} />
          <Route path="appointments" element={<AppointmentsPage />} />
          <Route path="notifications" element={<Navigate to="/records" replace />} />
          <Route path="records" element={<MedicalRecordsPage />} />
        </Route>
      </Routes>
    </AuthProvider>
  )
}

export default App

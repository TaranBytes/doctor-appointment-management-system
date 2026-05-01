import { useEffect, useState } from 'react'
import api from '../api/client'

function extractMessage(error, fallback) {
  return error?.response?.data?.message || fallback
}

export default function AppointmentsPage() {
  const [appointments, setAppointments] = useState([])
  const [status, setStatus] = useState('')
  const [error, setError] = useState('')

  async function loadAppointments() {
    setError('')
    try {
      const { data } = await api.get('/appointment/api/appointments')
      setAppointments(data)
    } catch (err) {
      setError(extractMessage(err, 'Failed to fetch appointments'))
    }
  }

  useEffect(() => {
    async function init() {
      setError('')
      try {
        const { data } = await api.get('/appointment/api/appointments')
        setAppointments(data)
      } catch (err) {
        setError(extractMessage(err, 'Failed to fetch appointments'))
      }
    }
    init()
  }, [])

  async function cancelAppointment(id) {
    setStatus('')
    setError('')
    try {
      await api.delete(`/appointment/api/appointments/cancel/${id}`)
      setStatus(`Appointment ${id} cancelled`)
      loadAppointments()
    } catch (err) {
      setError(extractMessage(err, 'Failed to cancel appointment'))
    }
  }

  async function confirmAppointment(id) {
    setStatus('')
    setError('')
    try {
      await api.patch(`/appointment/api/appointments/confirm/${id}`)
      setStatus(`Appointment ${id} confirmed`)
      loadAppointments()
    } catch (err) {
      setError(extractMessage(err, 'Failed to confirm appointment'))
    }
  }

  return (
    <section className="card">
      <h2>Appointments</h2>
      <div className="button-row">
        <button type="button" onClick={loadAppointments}>
          Refresh
        </button>
      </div>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Doctor</th>
            <th>Patient</th>
            <th>Time</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {appointments.map((item) => (
            <tr key={item.id}>
              <td>{item.id}</td>
              <td>{item.doctorName || item.doctorId}</td>
              <td>{item.patientName}</td>
              <td>{item.appointmentTime}</td>
              <td>{item.status}</td>
              <td>
                <div className="button-row">
                  <button
                    type="button"
                    className="secondary-btn"
                    onClick={() => confirmAppointment(item.id)}
                    disabled={item.status !== 'BOOKED'}
                  >
                    Confirm
                  </button>
                  <button
                    type="button"
                    className="danger-btn"
                    onClick={() => cancelAppointment(item.id)}
                    disabled={item.status === 'CANCELLED'}
                  >
                    Cancel
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {status ? <p className="success-text">{status}</p> : null}
      {error ? <p className="error-text">{error}</p> : null}
    </section>
  )
}

import { useState } from 'react'
import api from '../api/client'
import useAuth from '../context/useAuth'

function extractMessage(error, fallback) {
  return error?.response?.data?.message || fallback
}

export default function MedicalRecordsPage() {
  const { user } = useAuth()
  const [appointmentId, setAppointmentId] = useState('')
  const [doctorId, setDoctorId] = useState('1')
  const [diagnosis, setDiagnosis] = useState('General check-up completed')
  const [prescription, setPrescription] = useState('Vitamin D tablets for 7 days')
  const [followUpDate, setFollowUpDate] = useState('2026-05-10')
  const [notes, setNotes] = useState('No major concerns')
  const [records, setRecords] = useState([])
  const [status, setStatus] = useState('')
  const [error, setError] = useState('')

  async function createRecord() {
    setStatus('')
    setError('')
    try {
      const payload = {
        appointmentId: Number(appointmentId),
        userId: Number(user?.userId || 1),
        doctorId: Number(doctorId),
        diagnosis,
        prescription,
        followUpDate,
        notes,
      }
      const { data } = await api.post('/records/api/records', payload)
      setStatus(`Medical record ${data.id} created`)
      loadRecords()
    } catch (err) {
      setError(extractMessage(err, 'Failed to create medical record'))
    }
  }

  async function loadRecords() {
    setError('')
    try {
      const { data } = await api.get('/records/api/records')
      setRecords(data)
    } catch (err) {
      setError(extractMessage(err, 'Failed to load records'))
    }
  }

  return (
    <section className="card">
      <h2>Medical Records</h2>
      <div className="form-grid">
        <label htmlFor="appointmentId">Appointment ID</label>
        <input
          id="appointmentId"
          type="number"
          value={appointmentId}
          onChange={(e) => setAppointmentId(e.target.value)}
        />

        <label htmlFor="doctorId">Doctor ID</label>
        <input id="doctorId" type="number" value={doctorId} onChange={(e) => setDoctorId(e.target.value)} />

        <label htmlFor="diagnosis">Diagnosis</label>
        <input id="diagnosis" value={diagnosis} onChange={(e) => setDiagnosis(e.target.value)} />

        <label htmlFor="prescription">Prescription</label>
        <input id="prescription" value={prescription} onChange={(e) => setPrescription(e.target.value)} />

        <label htmlFor="followUpDate">Follow-up Date</label>
        <input id="followUpDate" value={followUpDate} onChange={(e) => setFollowUpDate(e.target.value)} />

        <label htmlFor="notes">Notes</label>
        <textarea id="notes" value={notes} onChange={(e) => setNotes(e.target.value)} />
      </div>
      <div className="button-row">
        <button type="button" onClick={createRecord}>
          Create Record
        </button>
        <button type="button" className="secondary-btn" onClick={loadRecords}>
          Load Records
        </button>
      </div>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Appointment</th>
            <th>User</th>
            <th>Doctor</th>
            <th>Diagnosis</th>
            <th>Prescription</th>
          </tr>
        </thead>
        <tbody>
          {records.map((item) => (
            <tr key={item.id}>
              <td>{item.id}</td>
              <td>{item.appointmentId}</td>
              <td>{item.userId}</td>
              <td>{item.doctorId}</td>
              <td>{item.diagnosis}</td>
              <td>{item.prescription}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {status ? <p className="success-text">{status}</p> : null}
      {error ? <p className="error-text">{error}</p> : null}
    </section>
  )
}

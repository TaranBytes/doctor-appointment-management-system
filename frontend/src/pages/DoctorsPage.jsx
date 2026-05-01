import { useEffect, useMemo, useState } from 'react'
import api from '../api/client'
import useAuth from '../context/useAuth'

function extractMessage(error, fallback) {
  return error?.response?.data?.message || fallback
}

export default function DoctorsPage() {
  const { user } = useAuth()
  const [doctors, setDoctors] = useState([])
  const [doctorId, setDoctorId] = useState('')
  const [slot, setSlot] = useState('')
  const [patientName, setPatientName] = useState('Demo User')
  const [status, setStatus] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadDoctors() {
      try {
        const { data } = await api.get('/doctor/api/doctors')
        setDoctors(data)
        if (data.length > 0) {
          setDoctorId(String(data[0].id))
          if (data[0].availableSlots?.length > 0) {
            setSlot(data[0].availableSlots[0])
          }
        }
      } catch (err) {
        setError(extractMessage(err, 'Failed to load doctors'))
      }
    }
    loadDoctors()
  }, [])

  const selectedDoctor = useMemo(
    () => doctors.find((item) => String(item.id) === doctorId),
    [doctors, doctorId],
  )

  const selectedSlots = selectedDoctor?.availableSlots || []

  function onDoctorChange(nextDoctorId) {
    setDoctorId(nextDoctorId)
    const doctor = doctors.find((item) => String(item.id) === nextDoctorId)
    const firstSlot = doctor?.availableSlots?.[0] || ''
    setSlot(firstSlot)
  }

  async function bookAppointment() {
    if (!doctorId || !slot) {
      setError('Please select a doctor and slot')
      return
    }
    setStatus('')
    setError('')
    try {
      const payload = {
        userId: user?.userId || 1,
        doctorId: Number(doctorId),
        appointmentTime: slot,
        patientName,
        patientEmail: user?.email || 'demo@test.com',
      }
      const { data } = await api.post('/appointment/api/appointments/book', payload)
      setStatus(`Appointment booked with ID ${data.id}`)
    } catch (err) {
      setError(extractMessage(err, 'Failed to book appointment'))
    }
  }

  return (
    <div className="stack">
      <section className="card">
        <h2>Doctors</h2>
        <p className="muted">Select a doctor and book an available slot.</p>
        <div className="form-grid">
          <label htmlFor="doctor">Doctor</label>
          <select id="doctor" value={doctorId} onChange={(e) => onDoctorChange(e.target.value)}>
            {doctors.map((doctor) => (
              <option key={doctor.id} value={doctor.id}>
                {doctor.name} ({doctor.specialization})
              </option>
            ))}
          </select>

          <label htmlFor="slot">Available Slot</label>
          <select id="slot" value={slot} onChange={(e) => setSlot(e.target.value)}>
            {selectedSlots.map((item) => (
              <option key={item} value={item}>
                {item}
              </option>
            ))}
          </select>

          <label htmlFor="patientName">Patient Name</label>
          <input
            id="patientName"
            value={patientName}
            onChange={(e) => setPatientName(e.target.value)}
          />
        </div>
        <div className="button-row">
          <button type="button" onClick={bookAppointment}>
            Book Appointment
          </button>
        </div>
        {status ? <p className="success-text">{status}</p> : null}
        {error ? <p className="error-text">{error}</p> : null}
      </section>
    </div>
  )
}

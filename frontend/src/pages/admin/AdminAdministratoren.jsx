import { useEffect, useState } from 'react'
import { useAuth } from '../../AuthContext'
import { apiFetch } from '../../api'

export default function AdminAdministratoren() {
  const { accessToken } = useAuth()
  const [admins, setAdmins] = useState([])
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [laden, setLaden] = useState(true)
  const [speichern, setSpeichern] = useState(false)
  const [fehler, setFehler] = useState('')
  const [erfolg, setErfolg] = useState('')

  useEffect(() => {
    let cancelled = false
    apiFetch('/api/v1/admin/users', { accessToken })
      .then((result) => {
        if (!cancelled) setAdmins(Array.isArray(result) ? result : [])
      })
      .catch((error) => {
        if (!cancelled) setFehler(error.message)
      })
      .finally(() => {
        if (!cancelled) setLaden(false)
      })
    return () => {
      cancelled = true
    }
  }, [accessToken])

  async function createAdmin(event) {
    event.preventDefault()
    setFehler('')
    setErfolg('')
    setSpeichern(true)

    try {
      const created = await apiFetch('/api/v1/admin/users', {
        method: 'POST',
        accessToken,
        body: JSON.stringify({ email: email.trim(), password }),
      })
      setAdmins((current) => [...current, created].sort((a, b) => a.email.localeCompare(b.email)))
      setEmail('')
      setPassword('')
      setErfolg(`Administrator ${created.email} wurde angelegt.`)
    } catch (error) {
      setFehler(error.message)
    } finally {
      setSpeichern(false)
    }
  }

  return (
    <section className="admin-page">
      <div className="admin-page-heading">
        <div>
          <p className="helper-overline">Kontoverwaltung</p>
          <h2>Administratoren</h2>
          <p>Bestehende Administratoren anzeigen und weitere Konten anlegen.</p>
        </div>
      </div>

      {fehler && <p className="login-error" role="alert">{fehler}</p>}
      {erfolg && <p className="admin-success" role="status">{erfolg}</p>}

      <form className="detail-card admin-user-form" onSubmit={createAdmin}>
        <h3>Neuen Administrator anlegen</h3>
        <label>
          E-Mail-Adresse
          <input
            type="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            autoComplete="email"
            required
          />
        </label>
        <label>
          Passwort
          <input
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            autoComplete="new-password"
            minLength={12}
            maxLength={72}
            required
          />
        </label>
        <button className="btn-primary" type="submit" disabled={speichern}>
          {speichern ? 'Wird angelegt …' : 'Administrator anlegen'}
        </button>
      </form>

      <div className="admin-table-wrap">
        <table className="admin-table">
          <thead>
            <tr>
              <th>E-Mail-Adresse</th>
              <th>Rolle</th>
            </tr>
          </thead>
          <tbody>
            {laden ? (
              <tr><td colSpan="2">Administratoren werden geladen …</td></tr>
            ) : admins.map((admin) => (
              <tr key={admin.id}>
                <td data-label="E-Mail-Adresse">{admin.email}</td>
                <td data-label="Rolle">Administrator</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}

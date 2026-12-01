import { useState } from 'react'
import { apiFetch } from '../api'
import { ADMIN_EMAIL } from '../data/site'

const emptyForm = {
  firma: '',
  kontaktperson: '',
  email: '',
  telefon: '',
  anliegen: 'Praktikumsstelle ausschreiben',
  rueckrufzeit: 'Vormittags (08:00–12:00 Uhr)',
  nachricht: '',
  datenschutzBestaetigt: false,
}

export default function Firmenkontakt() {
  const [form, setForm] = useState(emptyForm)
  const [fehler, setFehler] = useState('')
  const [erfolg, setErfolg] = useState('')
  const [sendet, setSendet] = useState(false)

  async function senden(event) {
    event.preventDefault()
    setFehler('')
    setErfolg('')
    setSendet(true)
    try {
      await apiFetch('/api/v1/contact/firmen', {
        method: 'POST',
        body: JSON.stringify(form),
      })
      setForm(emptyForm)
      setErfolg('Danke! Deine Anfrage wurde per E-Mail versendet.')
    } catch (error) {
      setFehler(error.message)
    } finally {
      setSendet(false)
    }
  }

  function aendern(event) {
    const { name, value, type, checked } = event.target
    setForm((aktuell) => ({ ...aktuell, [name]: type === 'checkbox' ? checked : value }))
  }

  return (
    <>
      <header className="hero hero-compact">
        <div className="hero-inner">
          <p className="eyebrow">Zusammen Praktika ermöglichen</p>
          <h1>Für Firmen</h1>
          <p className="lede">
            Sie möchten ein IT-Berufspraktikum anbieten? Wir unterstützen Sie
            dabei, Ihre Stelle passenden Praktikantinnen und Praktikanten
            vorzustellen.
          </p>
        </div>
      </header>

      <main className="content company-contact-layout">
        <section className="company-contact-intro">
          <p className="helper-overline">Persönlich betreut</p>
          <h2>Wir kümmern uns um die Ausschreibung.</h2>
          <p>
            Teilen Sie uns mit, worum es geht und wann wir Sie am besten
            erreichen. Der Admin meldet sich, um die nächsten Schritte mit
            Ihnen zu besprechen.
          </p>
          <div className="company-contact-note">
            <span className="company-contact-note-icon" aria-hidden="true">✓</span>
            <p>
              Noch keine fertige Ausschreibung? Kein Problem – wir besprechen
              gemeinsam, welche Angaben benötigt werden.
            </p>
          </div>
          <div className="company-contact-email">
            <span>Kontakt per E-Mail</span>
            <a href={`mailto:${ADMIN_EMAIL}`}>{ADMIN_EMAIL}</a>
          </div>
        </section>

        <form className="detail-card form company-contact-form" onSubmit={senden}>
          <div>
            <p className="helper-overline">Rückruf anfragen</p>
            <h2>Wie erreichen wir Sie?</h2>
          </div>
          <div className="row">
            <label>
              Firma
              <input
                name="firma"
                autoComplete="organization"
                required
                maxLength={160}
                value={form.firma}
                onChange={aendern}
              />
            </label>
            <label>
              Kontaktperson
              <input
                name="kontaktperson"
                autoComplete="name"
                required
                maxLength={160}
                value={form.kontaktperson}
                onChange={aendern}
              />
            </label>
          </div>
          <div className="row">
            <label>
              E-Mail
              <input
                name="email"
                type="email"
                autoComplete="email"
                required
                maxLength={254}
                value={form.email}
                onChange={aendern}
              />
            </label>
            <label>
              Telefonnummer
              <input
                name="telefon"
                type="tel"
                autoComplete="tel"
                required
                maxLength={40}
                value={form.telefon}
                onChange={aendern}
              />
            </label>
          </div>
          <div className="row">
            <label>
              Anliegen
              <select name="anliegen" value={form.anliegen} onChange={aendern}>
                <option>Praktikumsstelle ausschreiben</option>
                <option>Mehr über die Plattform erfahren</option>
                <option>Bestehende Ausschreibung besprechen</option>
                <option>Anderes Anliegen</option>
              </select>
            </label>
            <label>
              Bevorzugte Rückrufzeit
              <select
                name="rueckrufzeit"
                value={form.rueckrufzeit}
                onChange={aendern}
              >
                <option>Vormittags (08:00–12:00 Uhr)</option>
                <option>Nachmittags (13:00–17:00 Uhr)</option>
                <option>Keine Präferenz</option>
              </select>
            </label>
          </div>
          <label>
            Nachricht <span className="optional-label">(optional)</span>
            <textarea
              name="nachricht"
              rows={4}
              maxLength={3000}
              value={form.nachricht}
              onChange={aendern}
              placeholder="Gibt es schon Details zur Praktikumsstelle?"
            />
          </label>
          <label className="company-contact-consent">
            <input
              type="checkbox"
              name="datenschutzBestaetigt"
              checked={form.datenschutzBestaetigt}
              onChange={aendern}
              required
            />
            <span>
              Ich bin einverstanden, dass meine Angaben zur Beantwortung meiner
              Anfrage per E-Mail an den Plattformkontakt weitergeleitet werden.
            </span>
          </label>
          {fehler && <p className="login-error" role="alert">{fehler}</p>}
          {erfolg && <p className="company-contact-success" role="status">{erfolg}</p>}
          <button type="submit" className="btn-primary" disabled={sendet}>
            {sendet ? 'Anfrage wird gesendet …' : 'Anfrage direkt senden'}
          </button>
          <p className="company-contact-disclaimer">
            Die Angaben werden per E-Mail übermittelt und nicht auf der Website
            gespeichert. Bitte senden Sie keine vertraulichen oder besonders
            schützenswerten Daten.
          </p>
        </form>
      </main>
    </>
  )
}

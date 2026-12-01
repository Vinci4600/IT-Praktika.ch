import { useState } from 'react'
import { useAuth } from '../AuthContext'

const MAX_TEXT_LENGTH = 12000

const tipps = [
  'Nenne konkrete Projekte, an denen du gearbeitet hast.',
  'Passe dein Schreiben an die Firma und das Praktikum an.',
  'Fasse deine Unterlagen am besten als übersichtliche PDF-Dateien zusammen.',
]

export default function Bewerbungshelfer() {
  const { apiRequest } = useAuth()
  const [motivationsschreiben, setMotivationsschreiben] = useState('')
  const [lebenslauf, setLebenslauf] = useState('')
  const [einwilligung, setEinwilligung] = useState(false)
  const [feedback, setFeedback] = useState('')
  const [fehler, setFehler] = useState('')
  const [laedt, setLaedt] = useState(false)

  async function feedbackAnfordern(event) {
    event.preventDefault()
    setFehler('')
    setFeedback('')

    if (!motivationsschreiben.trim() && !lebenslauf.trim()) {
      setFehler('Füge mindestens ein Motivationsschreiben oder einen Lebenslauf ein.')
      return
    }

    setLaedt(true)
    try {
      const result = await apiRequest('/api/v1/bewerbungshelfer/feedback', {
        method: 'POST',
        body: JSON.stringify({ motivationsschreiben, lebenslauf }),
      })
      if (typeof result?.feedback !== 'string' || !result.feedback.trim()) {
        throw new Error('Die API hat kein Feedback zurückgegeben.')
      }
      setFeedback(result.feedback)
    } catch (error) {
      setFehler(error.message)
    } finally {
      setLaedt(false)
    }
  }

  return (
    <>
      <header className="hero hero-compact">
        <div className="hero-inner">
          <p className="eyebrow">Dein nächster Schritt</p>
          <h1>Bewerbungshelfer</h1>
          <p className="lede">
            Mit einer guten Vorbereitung kommst du deinem IT-Praktikum näher.
            Hier findest du die wichtigsten Bausteine für deine Bewerbung.
          </p>
        </div>
      </header>

      <main className="content helper-content">
        <section className="helper-section helper-ai" aria-labelledby="helper-ai-title">
          <div className="helper-section-heading">
            <div>
              <p className="helper-overline">Bewerbungshelfer</p>
              <h2 id="helper-ai-title">Feedback zu deinen Unterlagen</h2>
            </div>
          </div>
          <p>
            Füge dein Motivationsschreiben und/oder den Text deines Lebenslaufs ein.
            Unser Bewerbungshelfer gibt dir konkrete Verbesserungsvorschläge.
            Mindestens eines der beiden Felder muss ausgefüllt sein.
          </p>
          <form className="helper-ai-form" onSubmit={feedbackAnfordern}>
            <div className="helper-ai-fields">
              <label>
                Motivationsschreiben
                <textarea
                  value={motivationsschreiben}
                  onChange={(event) => setMotivationsschreiben(event.target.value)}
                  maxLength={MAX_TEXT_LENGTH}
                  rows={10}
                  placeholder="Füge hier dein Motivationsschreiben ein …"
                />
                <span className="helper-ai-counter">
                  {motivationsschreiben.length}/{MAX_TEXT_LENGTH}
                </span>
              </label>
              <label>
                Lebenslauf als Text
                <textarea
                  value={lebenslauf}
                  onChange={(event) => setLebenslauf(event.target.value)}
                  maxLength={MAX_TEXT_LENGTH}
                  rows={10}
                  placeholder="Füge hier den Text deines Lebenslaufs ein …"
                />
                <span className="helper-ai-counter">
                  {lebenslauf.length}/{MAX_TEXT_LENGTH}
                </span>
              </label>
            </div>
            <p className="helper-ai-privacy">
              Deine Texte werden zur Analyse an einen KI-Dienst von Google übermittelt
              und von unserer App nicht dauerhaft gespeichert. Beim kostenlosen
              Tarif kann Google eingereichte Inhalte zur Verbesserung seiner Produkte
              verwenden. Bitte entferne vorher Namen, Adresse, Telefonnummer und
              andere persönliche Angaben.
            </p>
            <label className="helper-ai-consent">
              <input
                type="checkbox"
                checked={einwilligung}
                onChange={(event) => setEinwilligung(event.target.checked)}
                required
              />
              <span>
                Ich habe die Hinweise gelesen und stimme zu, die anonymisierten Texte
                an den genannten KI-Dienst zu senden.
              </span>
            </label>
            <button className="btn-primary" type="submit" disabled={laedt || !einwilligung}>
              {laedt ? 'Feedback wird erstellt …' : 'Feedback anfordern'}
            </button>
          </form>
          {fehler && <p className="login-error" role="alert">{fehler}</p>}
          {feedback && (
            <section className="helper-ai-result" aria-labelledby="helper-ai-result-title">
              <h3 id="helper-ai-result-title">Dein Feedback</h3>
              <div>{feedback}</div>
            </section>
          )}
        </section>

        <section className="helper-section helper-tips" aria-labelledby="helper-tips-title">
          <p className="helper-overline">Kurz &amp; hilfreich</p>
          <h2 id="helper-tips-title">Drei Tipps für den letzten Check</h2>
          <ul>
            {tipps.map((tipp, index) => (
              <li key={tipp}>
                <span>{String(index + 1).padStart(2, '0')}</span>
                {tipp}
              </li>
            ))}
          </ul>
        </section>
      </main>
    </>
  )
}

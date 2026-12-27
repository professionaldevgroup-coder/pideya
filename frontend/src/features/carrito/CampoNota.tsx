import { useId } from 'react'

const MAXIMO = 200

interface CampoNotaProps {
  valor: string
  error?: string
  disabled?: boolean
  onCambio: (valor: string) => void
}

/** No corta el texto: pasado el máximo, la API lo rechaza con su mensaje. */
function CampoNota({ valor, error, disabled, onCambio }: CampoNotaProps) {
  const id = useId()
  return (
    <div className="acceso-campo nota">
      <label htmlFor={id}>Nota (opcional)</label>
      <input id={id} type="text" autoComplete="off" value={valor} disabled={disabled}
        aria-invalid={error !== undefined} aria-describedby={`${id}-contador`}
        onChange={(evento) => onCambio(evento.target.value)} />
      <small id={`${id}-contador`} className={valor.length > MAXIMO ? 'acceso-error' : 'nota-contador'}>
        {valor.length}/{MAXIMO}
      </small>
      {error && <p className="acceso-error">{error}</p>}
    </div>
  )
}

export default CampoNota

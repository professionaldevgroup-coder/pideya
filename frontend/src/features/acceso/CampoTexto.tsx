import { useId } from 'react'

interface CampoTextoProps {
  etiqueta: string
  tipo: 'text' | 'email' | 'password' | 'tel' | 'number' | 'datetime-local'
  autoComplete: string
  valor: string
  error?: string
  onCambio: (valor: string) => void
}

function CampoTexto({ etiqueta, tipo, autoComplete, valor, error, onCambio }: CampoTextoProps) {
  const id = useId()
  const idError = `${id}-error`

  return (
    <div className="acceso-campo">
      <label htmlFor={id}>{etiqueta}</label>
      <input
        id={id}
        type={tipo}
        autoComplete={autoComplete}
        value={valor}
        aria-invalid={error !== undefined}
        aria-describedby={error ? idError : undefined}
        onChange={(evento) => onCambio(evento.target.value)}
      />
      {error && (
        <p id={idError} className="acceso-error">
          {error}
        </p>
      )}
    </div>
  )
}

export default CampoTexto

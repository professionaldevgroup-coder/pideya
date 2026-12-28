import { Star } from 'lucide-react'
import './calificaciones.css'

function Estrellas({ puntaje }: { puntaje: number }) {
  return (
    <span className="estrellas" role="img" aria-label={`${puntaje} de 5 estrellas`}>
      {[1, 2, 3, 4, 5].map((n) => <Star key={n} aria-hidden className={n <= puntaje ? 'estrella llena' : 'estrella'} />)}
    </span>
  )
}

export default Estrellas

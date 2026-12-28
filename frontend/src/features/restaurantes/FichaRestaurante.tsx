import { Star } from 'lucide-react'
import type { ReactNode } from 'react'
import { enPromedio } from '../calificaciones/formatoPromedio.ts'
import type { CatalogoResponse } from './catalogoApi.ts'
import { enKilometros, enPesos } from './formatos.ts'
import { TIPO_COMIDA } from './tiposComida.ts'

/** La tarjeta del catálogo y el encabezado del menú: cambia solo la distribución. */
function FichaRestaurante({ restaurante, titulo }: { restaurante: CatalogoResponse; titulo: ReactNode }) {
  const { descripcion, tipoComida, abierto, distanciaKm, costoEnvio, pedidoMinimo, resumen } = restaurante
  const tipo = TIPO_COMIDA[tipoComida]
  return (
    <div className={abierto ? 'ficha' : 'ficha ficha-cerrada'}>
      <div className="ficha-portada">
        <img src={tipo.icono} alt="" />
      </div>
      <div className="ficha-cuerpo">
        {titulo}
        <strong className="ficha-estado">{abierto ? 'Abierto' : 'Cerrado'}</strong>
        <p className="ficha-suave">
          {tipo.nombre}
          {distanciaKm !== null && `, a ${enKilometros(distanciaKm)}`}
        </p>
        <p className="ficha-calificacion">
          <Star aria-hidden />
          {enPromedio(resumen)}
        </p>
        <p className="ficha-suave ficha-descripcion">{descripcion}</p>
        <p className="ficha-valores">
          {costoEnvio !== null && <strong>Envío: {enPesos(costoEnvio)}</strong>}
          <span>Pedido mínimo: {enPesos(pedidoMinimo)}</span>
        </p>
      </div>
    </div>
  )
}

export default FichaRestaurante

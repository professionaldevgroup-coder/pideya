import type { CatalogoResponse } from './catalogoApi.ts'
import { enKilometros, enPesos } from './formatos.ts'
import { TIPO_COMIDA } from './tiposComida.ts'

function FichaRestaurante({ restaurante }: { restaurante: CatalogoResponse }) {
  const { descripcion, tipoComida, abierto, distanciaKm, costoEnvio, pedidoMinimo } = restaurante
  const tipo = TIPO_COMIDA[tipoComida]
  return (
    <>
      <p className="restaurantes-tipo">
        <img src={tipo.icono} alt="" width={32} height={32} />
        {tipo.nombre}
      </p>
      <p><strong className={abierto ? 'restaurantes-abierto' : 'restaurantes-cerrado'}>
        {abierto ? 'Abierto' : 'Cerrado'}
      </strong></p>
      <p>{descripcion}</p>
      {distanciaKm !== null && <p>Distancia: {enKilometros(distanciaKm)}</p>}
      {costoEnvio !== null && <p>Envío: {enPesos(costoEnvio)}</p>}
      <p>Pedido mínimo: {enPesos(pedidoMinimo)}</p>
    </>
  )
}

export default FichaRestaurante

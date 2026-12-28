import { listarComentariosPropios } from '../calificaciones/calificacionesApi.ts'
import Comentarios from '../calificaciones/Comentarios.tsx'
import { enPesos } from './formatos.ts'
import FormularioHorario from './FormularioHorario.tsx'
import Menu from './Menu.tsx'
import { consultarMenu, consultarMiRestaurante } from './restaurantesApi.ts'
import { TIPO_COMIDA } from './tiposComida.ts'
import { useDatos } from './useDatos.ts'

function MiRestaurantePage() {
  const restaurante = useDatos(consultarMiRestaurante)
  const menu = useDatos(consultarMenu)
  const error = restaurante.error ?? menu.error
  const datos = restaurante.datos

  return (
    <>
      <main className="pagina mi-restaurante">
        {error && <p className="acceso-error" role="alert">{error}</p>}
        {!error && (!datos || !menu.datos) && <p role="status">Cargando…</p>}
        {datos && menu.datos && (
          <>
            <div className="restaurantes-titulo">
              <img src={TIPO_COMIDA[datos.tipoComida].icono} alt="" width={64} height={64} />
              <h1>{datos.nombre}</h1>
            </div>
            <p>{TIPO_COMIDA[datos.tipoComida].nombre} · {datos.direccion} · {datos.telefono}</p>
            <p>{datos.descripcion}</p>
            <p>Pedido mínimo: {enPesos(datos.pedidoMinimo)}</p>
            <p><strong>{datos.abiertoAhora ? 'Abierto ahora' : 'Cerrado ahora'}</strong></p>
            {datos.avisos.map((aviso) => <p key={aviso} className="acceso-aviso" role="status">{aviso}</p>)}
            <div className="mi-restaurante-columnas">
              <Menu categorias={menu.datos} onCambio={() => {
                menu.recargar()
                restaurante.recargar()
              }} />
              <FormularioHorario horario={datos.horario} onGuardado={restaurante.recargar} />
            </div>
            <Comentarios consultar={listarComentariosPropios} />
          </>
        )}
      </main>
    </>
  )
}

export default MiRestaurantePage

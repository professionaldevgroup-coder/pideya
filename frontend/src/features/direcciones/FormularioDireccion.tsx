import { CircleCheck } from 'lucide-react'
import { useId, useState } from 'react'
import marcador from '../../assets/icons/marcador-cliente.png'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import MapaPunto from '../restaurantes/MapaPunto.tsx'
import type { Punto } from '../restaurantes/restaurantesApi.ts'
import {
  crearDireccion, editarDireccion, ubicar, type DireccionResponse, type UbicacionResponse,
} from './direccionesApi.ts'

interface FormularioDireccionProps {
  /** Sin dirección, guarda una nueva. */
  guardada: DireccionResponse | null
  onGuardado: () => void
  onCancelar: () => void
}

function FormularioDireccion({ guardada, onGuardado, onCancelar }: FormularioDireccionProps) {
  const envio = useEnvio()
  const busqueda = useEnvio()
  const idResultados = useId()
  const [nombre, setNombre] = useState(guardada?.nombre ?? '')
  const [direccion, setDireccion] = useState(guardada?.direccion ?? '')
  const [indicaciones, setIndicaciones] = useState(guardada?.indicaciones ?? '')
  const [punto, setPunto] = useState<Punto | null>(guardada?.punto ?? null)
  const [confirmado, setConfirmado] = useState(guardada !== null)
  const [resultados, setResultados] = useState<UbicacionResponse[]>([])
  const [elegido, setElegido] = useState(0)
  // El mapa solo se centra al crearse: una clave nueva lo centra en el resultado elegido
  const [vistaMapa, setVistaMapa] = useState(0)

  const errorPunto = envio.errores.punto ?? envio.errores['punto.latitud'] ?? envio.errores['punto.longitud']

  function mover(nuevo: Punto) {
    setPunto(nuevo)
    setConfirmado(false)
  }

  function elegir(indice: number, lista: UbicacionResponse[]) {
    setElegido(indice)
    mover(lista[indice].punto)
    setVistaMapa((actual) => actual + 1)
  }

  function buscar() {
    setConfirmado(false)
    return busqueda.ejecutar(async () => {
      setResultados([])
      const encontrados = await ubicar(direccion)
      setResultados(encontrados)
      if (encontrados.length === 0) {
        return 'No encontramos esa dirección. Marca el punto tocando el mapa.'
      }
      elegir(0, encontrados)
      return 'Revisa el punto en el mapa. Si no es exacto, toca el lugar correcto.'
    })
  }

  async function guardar() {
    const datos = { nombre, direccion, indicaciones, punto }
    if (guardada) {
      await editarDireccion(guardada.id, datos)
    } else {
      await crearDireccion(datos)
    }
    onGuardado()
    return ''
  }

  return (
    <form className="con-mapa" noValidate onSubmit={(evento) => envio.enviar(evento, guardar)}>
      <div className="formulario-campos">
        <h2>{guardada ? 'Editar dirección' : 'Agregar dirección'}</h2>
        {envio.mensaje && <p className="acceso-error" role="alert">{envio.mensaje}</p>}
        <CampoTexto etiqueta="Nombre (por ejemplo, Casa)" tipo="text" autoComplete="off"
          valor={nombre} error={envio.errores.nombre} onCambio={setNombre} />
        <CampoTexto etiqueta="Dirección" tipo="text" autoComplete="street-address" valor={direccion}
          error={busqueda.errores.texto ?? envio.errores.direccion} onCambio={setDireccion} />
        <button type="button" className="secundario" disabled={busqueda.enviando} onClick={buscar}>
          {busqueda.enviando ? 'Buscando…' : 'Ubicar en el mapa'}
        </button>
        {busqueda.exito && <p className="acceso-aviso" role="status">{busqueda.exito}</p>}
        {busqueda.mensaje && !busqueda.errores.texto && (
          <p className="acceso-error" role="alert">{busqueda.mensaje}</p>
        )}
        {resultados.length > 1 && (
          <div className="acceso-campo">
            <label htmlFor={idResultados}>Resultados</label>
            <select id={idResultados} value={elegido}
              onChange={(evento) => elegir(Number(evento.target.value), resultados)}>
              {resultados.map((resultado, indice) => (
                <option key={indice} value={indice}>{resultado.texto}</option>
              ))}
            </select>
          </div>
        )}
      </div>
      <div className="acceso-campo formulario-mapa">
        <span>Toca el mapa para marcar o corregir el punto de entrega</span>
        <MapaPunto key={vistaMapa} punto={punto} icono={marcador} onCambio={mover} />
        {errorPunto && <p className="acceso-error">{errorPunto}</p>}
      </div>
      <div className="formulario-campos">
        {confirmado ? (
          <p className="estado-exito" role="status"><CircleCheck aria-hidden /> Punto confirmado</p>
        ) : (
          <button type="button" disabled={!punto} onClick={() => setConfirmado(true)}>Confirmar punto</button>
        )}
        <CampoTexto etiqueta="Indicaciones (opcional)" tipo="text" autoComplete="off" valor={indicaciones}
          error={envio.errores.indicaciones} onCambio={setIndicaciones} />
        <button type="submit" disabled={!confirmado || envio.enviando}>Guardar dirección</button>
        <button type="button" className="secundario" onClick={onCancelar}>Cancelar</button>
      </div>
    </form>
  )
}

export default FormularioDireccion

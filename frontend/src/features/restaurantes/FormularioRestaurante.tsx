import { useId, useState } from 'react'
import marcador from '../../assets/icons/marcador-restaurante.png'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { aNumero } from './formatos.ts'
import MapaPunto from './MapaPunto.tsx'
import {
  editarRestaurante, registrarRestaurante, TIPOS_COMIDA,
  type DatosRestauranteRequest, type RestauranteResponse,
} from './restaurantesApi.ts'
import { TIPO_COMIDA } from './tiposComida.ts'

interface FormularioRestauranteProps {
  /** Sin restaurante, registra uno nuevo con su cuenta. */
  restaurante: RestauranteResponse | null
  onGuardado: () => void
  onCancelar: () => void
}

function FormularioRestaurante({ restaurante, onGuardado, onCancelar }: FormularioRestauranteProps) {
  const { errores, mensaje, enviando, enviar } = useEnvio()
  const idTipo = useId()
  const [nombre, setNombre] = useState(restaurante?.nombre ?? '')
  const [descripcion, setDescripcion] = useState(restaurante?.descripcion ?? '')
  const [tipo, setTipo] = useState(restaurante?.tipoComida ?? null)
  const [telefono, setTelefono] = useState(restaurante?.telefono ?? '')
  const [direccion, setDireccion] = useState(restaurante?.direccion ?? '')
  const [minimo, setMinimo] = useState(restaurante ? String(restaurante.pedidoMinimo) : '')
  const [punto, setPunto] = useState(restaurante?.punto ?? null)
  const [correo, setCorreo] = useState('')
  const [contrasena, setContrasena] = useState('')

  const error = (campo: string) => errores[campo] ?? errores[`datos.${campo}`]
  const errorPunto = error('punto.latitud') ?? error('punto.longitud')

  async function guardar() {
    const datos: DatosRestauranteRequest = {
      nombre, descripcion, tipoComida: tipo, telefono, direccion, pedidoMinimo: aNumero(minimo), punto,
    }
    if (restaurante) {
      await editarRestaurante(restaurante.id, datos)
    } else {
      await registrarRestaurante(datos, { correo, contrasena })
    }
    onGuardado()
    return ''
  }

  return (
    <form className="con-mapa" noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      <div className="formulario-campos">
        <h2>{restaurante ? 'Editar restaurante' : 'Registrar restaurante'}</h2>
        {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
        <CampoTexto etiqueta="Nombre" tipo="text" autoComplete="off"
          valor={nombre} error={error('nombre')} onCambio={setNombre} />
        <CampoTexto etiqueta="Descripción" tipo="text" autoComplete="off"
          valor={descripcion} error={error('descripcion')} onCambio={setDescripcion} />
        <div className="acceso-campo">
          <label htmlFor={idTipo}>Tipo de comida</label>
          <select id={idTipo} value={tipo ?? ''} aria-invalid={error('tipoComida') !== undefined}
            onChange={(evento) => setTipo(TIPOS_COMIDA.find((t) => t === evento.target.value) ?? null)}>
            <option value="">Elige uno</option>
            {TIPOS_COMIDA.map((t) => <option key={t} value={t}>{TIPO_COMIDA[t].nombre}</option>)}
          </select>
          {error('tipoComida') && <p className="acceso-error">{error('tipoComida')}</p>}
      </div>
      <CampoTexto etiqueta="Teléfono" tipo="tel" autoComplete="off"
        valor={telefono} error={error('telefono')} onCambio={setTelefono} />
      <CampoTexto etiqueta="Dirección" tipo="text" autoComplete="off"
        valor={direccion} error={error('direccion')} onCambio={setDireccion} />
      <CampoTexto etiqueta="Pedido mínimo (pesos)" tipo="number" autoComplete="off"
        valor={minimo} error={error('pedidoMinimo')} onCambio={setMinimo} />
      </div>
      <div className="acceso-campo formulario-mapa">
        <span>Ubicación: toca el mapa para marcar el punto (opcional)</span>
        <MapaPunto punto={punto} icono={marcador} onCambio={setPunto} />
        {errorPunto && <p className="acceso-error">{errorPunto}</p>}
      </div>
      <div className="formulario-campos">
        {!restaurante && (
          <>
            <h3>Cuenta de acceso</h3>
            <CampoTexto etiqueta="Correo" tipo="email" autoComplete="off" valor={correo}
              error={errores['cuenta.correo'] ?? errores.correo} onCambio={setCorreo} />
            <CampoTexto etiqueta="Contraseña inicial" tipo="password" autoComplete="new-password"
              valor={contrasena} error={errores['cuenta.contrasena']} onCambio={setContrasena} />
          </>
        )}
        <button type="submit" disabled={enviando}>Guardar</button>
        <button type="button" className="secundario" onClick={onCancelar}>Cancelar</button>
      </div>
    </form>
  )
}

export default FormularioRestaurante

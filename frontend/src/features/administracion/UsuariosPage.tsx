import { useState, type SubmitEvent } from 'react'
import { useEnvio } from '../acceso/useEnvio.ts'
import { useDatos } from '../restaurantes/useDatos.ts'
import {
  cambiarBloqueo,
  listarUsuarios,
  NOMBRE_ROL,
  ROLES,
  type CuentaDto,
  type FiltroUsuarios,
} from './usuariosApi.ts'
import './administracion.css'

function UsuariosPage() {
  const [texto, setTexto] = useState('')
  const [rol, setRol] = useState('')
  const [bloqueado, setBloqueado] = useState('')
  const [busqueda, setBusqueda] = useState<{ filtro: FiltroUsuarios; pagina: number }>({
    filtro: { texto: '', rol: '', bloqueado: '' },
    pagina: 1,
  })

  function buscar(evento: SubmitEvent) {
    evento.preventDefault()
    setBusqueda({ filtro: { texto, rol, bloqueado }, pagina: 1 })
  }

  return (
    <main className="pagina">
      <h1>Usuarios</h1>
      <form className="administracion-filtros" role="search" onSubmit={buscar}>
        <label>
          Nombre o correo
          <input type="search" value={texto} onChange={(e) => setTexto(e.target.value)} />
        </label>
        <label>
          Rol
          <select value={rol} onChange={(e) => setRol(e.target.value)}>
            <option value="">Todos</option>
            {ROLES.map((r) => <option key={r} value={r}>{NOMBRE_ROL[r]}</option>)}
          </select>
        </label>
        <label>
          Estado
          <select value={bloqueado} onChange={(e) => setBloqueado(e.target.value)}>
            <option value="">Todos</option>
            <option value="false">Activos</option>
            <option value="true">Bloqueados</option>
          </select>
        </label>
        <button type="submit">Buscar</button>
      </form>
      <Resultados key={JSON.stringify(busqueda)} {...busqueda}
        onPagina={(pagina) => setBusqueda({ ...busqueda, pagina })} />
    </main>
  )
}

interface ResultadosProps {
  filtro: FiltroUsuarios
  pagina: number
  onPagina: (pagina: number) => void
}

function Resultados({ filtro, pagina, onPagina }: ResultadosProps) {
  const { datos, error, recargar } = useDatos((signal) => listarUsuarios(filtro, pagina, signal))

  if (!datos) {
    return error
      ? <p className="acceso-error" role="alert">{error}</p>
      : <p role="status">Cargando…</p>
  }
  const { usuarios, totalPaginas } = datos
  return (
    <>
      {error && <p className="acceso-error" role="alert">{error}</p>}
      {usuarios.length === 0 && <p>No hay usuarios que coincidan.</p>}
      <ul className="restaurantes-lista">
        {usuarios.map((usuario) => <Fila key={usuario.id} usuario={usuario} onCambio={recargar} />)}
      </ul>
      {(totalPaginas > 1 || pagina > 1) && (
        <nav className="administracion-paginas" aria-label="Páginas">
          {pagina > 1 && (
            <button type="button" className="secundario" onClick={() => onPagina(pagina - 1)}>Anterior</button>
          )}
          <span>Página {pagina} de {totalPaginas}</span>
          {pagina < totalPaginas && (
            <button type="button" className="secundario" onClick={() => onPagina(pagina + 1)}>Siguiente</button>
          )}
        </nav>
      )}
    </>
  )
}

function Fila({ usuario, onCambio }: { usuario: CuentaDto; onCambio: () => void }) {
  const { mensaje, enviando, ejecutar } = useEnvio()

  function alternar() {
    const aviso = `¿Bloquear a ${usuario.nombre}? Se cerrarán sus sesiones.`
    if (!usuario.bloqueado && !window.confirm(aviso)) {
      return
    }
    void ejecutar(async () => {
      await cambiarBloqueo(usuario.id, !usuario.bloqueado)
      onCambio()
      return ''
    })
  }

  return (
    <li>
      <h2>{usuario.nombre}</h2>
      <p>{usuario.correo}</p>
      <p>{NOMBRE_ROL[usuario.rol]} · <strong>{usuario.bloqueado ? 'Bloqueado' : 'Activo'}</strong></p>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      {usuario.rol !== 'ADMINISTRADOR' && (
        <button type="button" className="secundario" disabled={enviando} onClick={alternar}
          aria-label={`${usuario.bloqueado ? 'Desbloquear' : 'Bloquear'} a ${usuario.nombre}`}>
          {usuario.bloqueado ? 'Desbloquear' : 'Bloquear'}
        </button>
      )}
    </li>
  )
}

export default UsuariosPage

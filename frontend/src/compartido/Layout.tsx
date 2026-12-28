import { MapPin, Menu, Search, ShoppingCart, X } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router'
import { mensajeDeError } from '../api/http.ts'
import logo from '../assets/icons/logo.png'
import type { Rol } from '../features/acceso/accesoApi.ts'
import { RUTA_POR_ROL } from '../features/acceso/rutasPorRol.ts'
import { useSesion } from '../features/acceso/sesionContext.ts'
import { unidades } from '../features/carrito/unidades.ts'
import BotonNotificaciones from '../features/notificaciones/BotonNotificaciones.tsx'
import NotificacionesProvider from '../features/notificaciones/NotificacionesProvider.tsx'
import ClienteProvider from './ClienteProvider.tsx'
import { useCliente } from './clienteContext.ts'
import './Layout.css'

const ENLACES: Record<Rol, { ruta: string; texto: string }[]> = {
  CLIENTE: [
    { ruta: '/cliente', texto: 'Restaurantes' },
    { ruta: '/cliente/pedidos', texto: 'Mis pedidos' },
    { ruta: '/cliente/direcciones', texto: 'Mis direcciones' },
    { ruta: '/perfil', texto: 'Mi cuenta' },
  ],
  RESTAURANTE: [
    { ruta: '/restaurante/pedidos', texto: 'Pedidos' },
    { ruta: '/restaurante', texto: 'Mi restaurante' },
    { ruta: '/perfil', texto: 'Mi cuenta' },
  ],
  ADMINISTRADOR: [
    { ruta: '/administracion', texto: 'Restaurantes' },
    { ruta: '/administracion/tarifas', texto: 'Tarifas' },
    { ruta: '/administracion/cupones', texto: 'Cupones' },
    { ruta: '/administracion/usuarios', texto: 'Usuarios' },
    { ruta: '/administracion/reportes', texto: 'Reportes' },
    { ruta: '/perfil', texto: 'Mi cuenta' },
  ],
}

function Layout() {
  const { usuario } = useSesion()
  const contenido = (
    <>
      <Cabecera />
      <Outlet />
    </>
  )
  if (usuario?.rol === 'CLIENTE') {
    return (
      <ClienteProvider key={usuario.correo}>
        <NotificacionesProvider>{contenido}</NotificacionesProvider>
      </ClienteProvider>
    )
  }
  return usuario?.rol === 'RESTAURANTE'
    ? <NotificacionesProvider key={usuario.correo}>{contenido}</NotificacionesProvider>
    : contenido
}

function Cabecera() {
  const { usuario, cerrar } = useSesion()
  const [error, setError] = useState<string | null>(null)
  const cliente = usuario?.rol === 'CLIENTE'
  const { pathname } = useLocation()

  async function salir() {
    setError(null)
    try {
      await cerrar()
    } catch (causa) {
      setError(mensajeDeError(causa))
    }
  }

  return (
    <>
      {/* En celular la dirección y la búsqueda solo se muestran en el catálogo */}
      <header className={pathname === '/cliente' ? 'cabecera en-catalogo' : 'cabecera'}>
        <Link className="cabecera-logo" to={usuario ? RUTA_POR_ROL[usuario.rol] : '/ingresar'}>
          <span><img src={logo} alt="" width={40} height={40} /></span>
          PideYa
        </Link>
        {cliente && <Buscador />}
        {usuario && <Navegacion rol={usuario.rol} onSalir={salir} />}
        {cliente && <BotonNotificaciones ruta="/cliente/notificaciones" />}
        {usuario?.rol === 'RESTAURANTE' && <BotonNotificaciones ruta="/restaurante/notificaciones" />}
        {cliente && <BotonCarrito />}
      </header>
      {error && <p className="acceso-error cabecera-error" role="alert">{error}</p>}
    </>
  )
}

function Buscador() {
  const { direcciones, direccion, elegirDireccion, busqueda, setBusqueda } = useCliente()
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const lista = direcciones.datos ?? []

  function elegir(id: number) {
    elegirDireccion(id)
    // Las pantallas que no usan la dirección llevan al catálogo de la elegida
    const usaDireccion = ['/cliente', '/cliente/resumen'].includes(pathname)
      || pathname.startsWith('/cliente/restaurantes/') || pathname.startsWith('/cliente/pedidos/')
    if (!usaDireccion) {
      void navigate('/cliente')
    }
  }

  function buscar(texto: string) {
    setBusqueda(texto)
    if (pathname !== '/cliente') {
      void navigate('/cliente')
    }
  }

  return (
    <>
      {direccion && (
        <label className="cabecera-direccion">
          <MapPin aria-hidden />
          <select aria-label="Entregar en" value={direccion.id} onChange={(e) => elegir(Number(e.target.value))}>
            {lista.map((d) => <option key={d.id} value={d.id}>{d.nombre}: {d.direccion}</option>)}
          </select>
        </label>
      )}
      <label className="cabecera-busqueda">
        <Search aria-hidden />
        <input type="search" aria-label="Buscar por nombre o tipo de comida" placeholder="Busca un restaurante"
          value={busqueda} onChange={(e) => buscar(e.target.value)} />
      </label>
    </>
  )
}

function Navegacion({ rol, onSalir }: { rol: Rol; onSalir: () => void }) {
  const { key } = useLocation()
  // Queda abierto solo en la entrada del historial donde se abrió: al navegar se cierra
  const [abiertoEn, setAbiertoEn] = useState<string | null>(null)
  const abierto = abiertoEn === key
  const menu = useRef<HTMLDivElement>(null)
  const boton = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    if (!abierto) {
      return
    }
    function alTocarFuera(evento: PointerEvent) {
      if (evento.target instanceof Node && !menu.current?.contains(evento.target)) {
        setAbiertoEn(null)
      }
    }
    function alPulsarTecla(evento: KeyboardEvent) {
      if (evento.key === 'Escape') {
        setAbiertoEn(null)
        boton.current?.focus()
      }
    }
    document.addEventListener('pointerdown', alTocarFuera)
    document.addEventListener('keydown', alPulsarTecla)
    return () => {
      document.removeEventListener('pointerdown', alTocarFuera)
      document.removeEventListener('keydown', alPulsarTecla)
    }
  }, [abierto])

  return (
    <div ref={menu} className="cabecera-menu">
      <button ref={boton} type="button" className="cabecera-boton-menu" aria-expanded={abierto}
        aria-label={abierto ? 'Cerrar menú' : 'Abrir menú'} onClick={() => setAbiertoEn(abierto ? null : key)}>
        {abierto ? <X aria-hidden /> : <Menu aria-hidden />}
      </button>
      <nav className={abierto ? 'abierto' : undefined} onClick={() => setAbiertoEn(null)}>
        {ENLACES[rol].map(({ ruta, texto }) => (
          <NavLink key={ruta} end to={ruta}>
            {texto}
          </NavLink>
        ))}
        <button type="button" onClick={onSalir}>Cerrar sesión</button>
      </nav>
    </div>
  )
}

function BotonCarrito() {
  const total = unidades(useCliente().carrito.datos)
  return (
    <Link className="cabecera-carrito" to="/cliente/carrito"
      aria-label={`Carrito, ${total}`}>
      <ShoppingCart aria-hidden />
      <span className="cabecera-carrito-texto">Carrito,</span>
      {total}
    </Link>
  )
}

export default Layout

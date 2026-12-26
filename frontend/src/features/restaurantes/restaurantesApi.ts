import { pedir } from '../../api/http.ts'
import { leerLista, logico, numero, objeto, opcion, opcional, texto } from '../../api/lectura.ts'

export const TIPOS_COMIDA = [
  'HAMBURGUESAS', 'PIZZA', 'POLLO', 'COMIDA_TIPICA', 'AREPAS', 'SUSHI', 'SALUDABLE', 'POSTRES', 'BEBIDAS',
] as const
export type TipoComida = (typeof TIPOS_COMIDA)[number]

const ESTADOS = ['ACTIVO', 'SUSPENDIDO'] as const
export type EstadoRestaurante = (typeof ESTADOS)[number]

export const DIAS = ['LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO', 'DOMINGO'] as const
export type DiaSemana = (typeof DIAS)[number]

export interface Punto {
  latitud: number
  longitud: number
}

export interface DatosRestauranteRequest {
  nombre: string
  descripcion: string
  tipoComida: TipoComida | null
  telefono: string
  direccion: string
  pedidoMinimo: number | null
  punto: Punto | null
}

export interface CuentaRestauranteRequest {
  correo: string
  contrasena: string
}

export interface RestauranteResponse extends DatosRestauranteRequest {
  id: number
  tipoComida: TipoComida
  pedidoMinimo: number
  estado: EstadoRestaurante
  correo: string
}

export interface DiaHorario {
  dia: DiaSemana
  apertura: string
  cierre: string
}

export interface MiRestauranteResponse {
  nombre: string
  descripcion: string
  tipoComida: TipoComida
  telefono: string
  direccion: string
  pedidoMinimo: number
  estado: EstadoRestaurante
  horario: DiaHorario[]
  abiertoAhora: boolean
  admitePedidos: boolean
  avisos: string[]
}

export interface ProductoRequest {
  categoriaId: number
  nombre: string
  descripcion: string
  precio: number | null
}

export interface ProductoResponse {
  id: number
  categoriaId: number
  nombre: string
  descripcion: string | null
  precio: number
  disponible: boolean
}

export interface CategoriaResponse {
  id: number
  nombre: string
  productos: ProductoResponse[]
}

const ADMINISTRACION = '/api/administracion/restaurantes'

export async function listarRestaurantes(signal: AbortSignal): Promise<RestauranteResponse[]> {
  return leerLista(await pedir(ADMINISTRACION, { signal }), leerRestaurante)
}

export async function registrarRestaurante(datos: DatosRestauranteRequest, cuenta: CuentaRestauranteRequest) {
  await pedir(ADMINISTRACION, { metodo: 'POST', cuerpo: { datos, cuenta } })
}

export async function editarRestaurante(id: number, datos: DatosRestauranteRequest) {
  await pedir(`${ADMINISTRACION}/${id}`, { metodo: 'PUT', cuerpo: datos })
}

export async function cambiarEstado(id: number, estado: EstadoRestaurante) {
  await pedir(`${ADMINISTRACION}/${id}/estado`, { metodo: 'PUT', cuerpo: { estado } })
}

export async function consultarMiRestaurante(signal: AbortSignal): Promise<MiRestauranteResponse> {
  return leerMiRestaurante(await pedir('/api/restaurante/restaurantes/actual', { signal }))
}

export async function guardarHorario(dias: DiaHorario[]): Promise<void> {
  await pedir('/api/restaurante/horarios', { metodo: 'PUT', cuerpo: { dias } })
}

export async function consultarMenu(signal: AbortSignal): Promise<CategoriaResponse[]> {
  return leerLista(await pedir('/api/restaurante/categorias', { signal }), leerCategoria)
}

export async function crearCategoria(nombre: string) {
  await pedir('/api/restaurante/categorias', { metodo: 'POST', cuerpo: { nombre } })
}

export async function renombrarCategoria(id: number, nombre: string) {
  await pedir(`/api/restaurante/categorias/${id}`, { metodo: 'PUT', cuerpo: { nombre } })
}

export async function eliminarCategoria(id: number) {
  await pedir(`/api/restaurante/categorias/${id}`, { metodo: 'DELETE' })
}

export async function crearProducto(producto: ProductoRequest) {
  await pedir('/api/restaurante/productos', { metodo: 'POST', cuerpo: producto })
}

export async function editarProducto(id: number, producto: ProductoRequest) {
  await pedir(`/api/restaurante/productos/${id}`, { metodo: 'PUT', cuerpo: producto })
}

export async function cambiarDisponibilidad(id: number, disponible: boolean) {
  await pedir(`/api/restaurante/productos/${id}/disponibilidad`, { metodo: 'PUT', cuerpo: { disponible } })
}

export async function eliminarProducto(id: number) {
  await pedir(`/api/restaurante/productos/${id}`, { metodo: 'DELETE' })
}

export function leerPunto(datos: unknown): Punto {
  const punto = objeto(datos)
  return { latitud: numero(punto.latitud), longitud: numero(punto.longitud) }
}

function leerComunes(r: Record<string, unknown>) {
  return {
    nombre: texto(r.nombre),
    descripcion: texto(r.descripcion),
    tipoComida: opcion(r.tipoComida, TIPOS_COMIDA),
    telefono: texto(r.telefono),
    direccion: texto(r.direccion),
    pedidoMinimo: numero(r.pedidoMinimo),
    estado: opcion(r.estado, ESTADOS),
  }
}

function leerRestaurante(datos: unknown): RestauranteResponse {
  const r = objeto(datos)
  return { ...leerComunes(r), id: numero(r.id), punto: opcional(r.punto, leerPunto), correo: texto(r.correo) }
}

function leerMiRestaurante(datos: unknown): MiRestauranteResponse {
  const r = objeto(datos)
  return {
    ...leerComunes(r),
    horario: leerLista(r.horario, (elemento) => {
      const dia = objeto(elemento)
      return { dia: opcion(dia.dia, DIAS), apertura: texto(dia.apertura), cierre: texto(dia.cierre) }
    }),
    abiertoAhora: logico(r.abiertoAhora),
    admitePedidos: logico(r.admitePedidos),
    avisos: leerLista(r.avisos, texto),
  }
}

function leerProducto(datos: unknown): ProductoResponse {
  const p = objeto(datos)
  return {
    id: numero(p.id),
    categoriaId: numero(p.categoriaId),
    nombre: texto(p.nombre),
    descripcion: opcional(p.descripcion, texto),
    precio: numero(p.precio),
    disponible: logico(p.disponible),
  }
}

export function leerCategoria(datos: unknown): CategoriaResponse {
  const c = objeto(datos)
  return { id: numero(c.id), nombre: texto(c.nombre), productos: leerLista(c.productos, leerProducto) }
}

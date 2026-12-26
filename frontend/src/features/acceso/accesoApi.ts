import { esObjeto, pedir } from '../../api/http.ts'

const ROLES = ['CLIENTE', 'RESTAURANTE', 'ADMINISTRADOR'] as const

export type Rol = (typeof ROLES)[number]

export interface UsuarioResponse {
  nombre: string
  correo: string
  rol: Rol
}

export interface RegistroRequest {
  nombre: string
  correo: string
  contrasena: string
}

export interface InicioSesionRequest {
  correo: string
  contrasena: string
}

export interface RestablecimientoRequest {
  token: string
  contrasena: string
}

export interface CambioContrasenaRequest {
  contrasenaActual: string
  contrasenaNueva: string
}

export async function registrar(registro: RegistroRequest): Promise<void> {
  await pedir('/api/usuarios', { metodo: 'POST', cuerpo: registro })
}

export async function iniciarSesion(inicio: InicioSesionRequest): Promise<UsuarioResponse> {
  return leerUsuario(await pedir('/api/sesiones', { metodo: 'POST', cuerpo: inicio }))
}

export async function consultarSesion(signal: AbortSignal): Promise<UsuarioResponse> {
  return leerUsuario(await pedir('/api/sesiones/actual', { signal }))
}

export async function cerrarSesion(): Promise<void> {
  await pedir('/api/sesiones/actual', { metodo: 'DELETE' })
}

export async function solicitarRecuperacion(correo: string): Promise<void> {
  await pedir('/api/recuperaciones', { metodo: 'POST', cuerpo: { correo } })
}

export async function restablecerContrasena(restablecimiento: RestablecimientoRequest): Promise<void> {
  await pedir('/api/restablecimientos', { metodo: 'POST', cuerpo: restablecimiento })
}

export async function consultarPerfil(signal: AbortSignal): Promise<UsuarioResponse> {
  return leerUsuario(await pedir('/api/perfiles/actual', { signal }))
}

export async function guardarPerfil(nombre: string): Promise<UsuarioResponse> {
  return leerUsuario(await pedir('/api/perfiles/actual', { metodo: 'PUT', cuerpo: { nombre } }))
}

export async function cambiarContrasena(cambio: CambioContrasenaRequest): Promise<void> {
  await pedir('/api/perfiles/actual/contrasena', { metodo: 'PUT', cuerpo: cambio })
}

function leerUsuario(datos: unknown): UsuarioResponse {
  if (esObjeto(datos) && typeof datos.nombre === 'string' && typeof datos.correo === 'string' && esRol(datos.rol)) {
    return { nombre: datos.nombre, correo: datos.correo, rol: datos.rol }
  }
  throw new Error('Respuesta inesperada al consultar el usuario')
}

function esRol(valor: unknown): valor is Rol {
  return ROLES.some((rol) => rol === valor)
}

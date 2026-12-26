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

function leerUsuario(datos: unknown): UsuarioResponse {
  if (esObjeto(datos) && typeof datos.nombre === 'string' && typeof datos.correo === 'string' && esRol(datos.rol)) {
    return { nombre: datos.nombre, correo: datos.correo, rol: datos.rol }
  }
  throw new Error('Respuesta inesperada al consultar el usuario')
}

function esRol(valor: unknown): valor is Rol {
  return ROLES.some((rol) => rol === valor)
}

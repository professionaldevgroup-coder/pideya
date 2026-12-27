import { ErrorApi } from '../../api/http.ts'
import { useCliente } from '../../compartido/clienteContext.ts'
import { useEnvio } from '../acceso/useEnvio.ts'

/**
 * Un cambio sobre una línea. Los controles siguen ocupados hasta mostrar lo que dice el servidor,
 * se haya aceptado o no.
 */
export function useCambioLinea(onDesaparecida: (mensaje: string) => void) {
  const { carrito } = useCliente()
  const { errores, mensaje, enviando, ejecutar } = useEnvio()

  function cambiar(llamada: () => Promise<void>, onRechazo?: () => void) {
    return ejecutar(async () => {
      try {
        await llamada()
      } catch (causa) {
        // La línea ya no está: el mensaje se muestra en el carrito
        if (causa instanceof ErrorApi && causa.estado === 404) {
          onDesaparecida(causa.message)
        }
        onRechazo?.()
        throw causa
      } finally {
        await carrito.recargar()
      }
      return ''
    })
  }

  return { errores, mensaje: errores.nota ?? errores.cantidad ?? mensaje, enviando, cambiar }
}

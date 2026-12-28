import { useEffect, useState } from 'react'
import { abrirSeguimiento, type InicioSeguimientoResponse, type PosicionResponse } from './seguimientoApi.ts'

const REINTENTAR_EN = 3_000

/** La API envía algo cada 5 segundos o menos: con más silencio, la conexión se cortó sin avisar. */
const SILENCIO_MAXIMO = 10_000

/**
 * Sigue el pedido hasta que se entrega o se sale de la página. Si la conexión se corta conserva lo último recibido
 * y abre otra. No usa la reconexión del navegador, porque no reintenta después de un error HTTP.
 */
export function useSeguimiento(pedidoId: number, onEntregado: () => void) {
  const [inicio, setInicio] = useState<InicioSeguimientoResponse | null>(null)
  const [posicion, setPosicion] = useState<PosicionResponse | null>(null)
  const [reconectando, setReconectando] = useState(false)

  useEffect(() => {
    let cerrar: () => void
    let espera: number | undefined

    function terminar() {
      window.clearTimeout(espera)
      cerrar()
    }
    function vigilar() {
      window.clearTimeout(espera)
      espera = window.setTimeout(reconectar, SILENCIO_MAXIMO)
    }
    function reconectar() {
      terminar()
      setReconectando(true)
      espera = window.setTimeout(abrir, REINTENTAR_EN)
    }
    function abrir() {
      vigilar()
      cerrar = abrirSeguimiento(pedidoId, {
        alIniciar: setInicio,
        alMover: (recibida) => {
          vigilar()
          setReconectando(false)
          setPosicion(recibida)
          if (recibida.estado === 'ENTREGADO') {
            terminar()
            onEntregado()
          }
        },
        alFallar: reconectar,
      })
    }

    abrir()
    return terminar
    // onEntregado cambia en cada render: solo importa el pedido
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pedidoId])

  return { inicio, posicion, reconectando }
}

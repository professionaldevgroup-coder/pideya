import { divIcon, latLng, type LatLng, type Marker as Marcador } from 'leaflet'
import { useEffect, useRef, useState } from 'react'
import { Marker, useMap } from 'react-leaflet'
import moto from '../../assets/icons/moto-domiciliario.png'
import type { Punto } from '../restaurantes/restaurantesApi.ts'

interface MotoEnRutaProps {
  ruta: Punto[]
  punto: Punto
  /** Índice del último punto de la ruta por el que pasó. */
  tramo: number
}

const ICONO = divIcon({
  html: `<img src="${moto}" alt="">`,
  className: 'seguimiento-moto',
  iconSize: [48, 48],
  iconAnchor: [24, 24],
})

/** Después de una pausa mayor, como una reconexión, salta a donde va. */
const DESLIZAMIENTO_MAXIMO = 6_000

/** Se desliza por la ruta desde donde está hasta la última posición recibida, mirando hacia donde avanza. */
function MotoEnRuta({ ruta, punto, tramo }: MotoEnRutaProps) {
  const mapa = useMap()
  const marcador = useRef<Marcador>(null)
  const [salida] = useState(() => aLatLng(punto))
  const actual = useRef({ lugar: salida, tramo, recibido: -Infinity })

  useEffect(() => {
    const ahora = performance.now()
    const desde = actual.current
    const camino = [desde.lugar, ...ruta.slice(desde.tramo + 1, tramo + 1).map(aLatLng), aLatLng(punto)]
    const duracion = ahora - desde.recibido
    const saltar = duracion > DESLIZAMIENTO_MAXIMO
      || window.matchMedia('(prefers-reduced-motion: reduce)').matches
    let cuadro: number

    function pintar(fraccion: number) {
      const { lugar, vertice } = enFraccion(camino, fraccion)
      const tramoActual = desde.tramo + vertice
      marcador.current?.setLatLng(lugar)
      mirar(Math.min(tramoActual, ruta.length - 2))
      actual.current = { lugar, tramo: tramoActual, recibido: ahora }
    }
    function mirar(indice: number) {
      const imagen = marcador.current?.getElement()?.querySelector('img')
      const origen = mapa.project(aLatLng(ruta[indice]))
      const avance = mapa.project(aLatLng(ruta[indice + 1])).subtract(origen)
      if (imagen && (avance.x !== 0 || avance.y !== 0)) {
        imagen.style.transform = haciaDonde(avance.x, avance.y)
      }
    }
    function avanzar(instante: number) {
      const fraccion = Math.min(1, Math.max(0, (instante - ahora) / duracion))
      pintar(fraccion)
      if (fraccion < 1) {
        cuadro = requestAnimationFrame(avanzar)
      }
    }

    if (saltar) {
      pintar(1)
      return
    }
    cuadro = requestAnimationFrame(avanzar)
    return () => cancelAnimationFrame(cuadro)
    // La ruta es la misma durante todo el recorrido
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [punto, tramo])

  return <Marker ref={marcador} position={salida} icon={ICONO} interactive={false} keyboard={false} zIndexOffset={1000} />
}

function aLatLng({ latitud, longitud }: Punto): LatLng {
  return latLng(latitud, longitud)
}

/** El lugar a esa fracción del largo del camino, y el índice del último vértice por el que pasa. */
function enFraccion(camino: LatLng[], fraccion: number): { lugar: LatLng; vertice: number } {
  const ultimo = camino.length - 1
  const tramos = camino.slice(1).map((punto, i) => camino[i].distanceTo(punto))
  let faltan = fraccion * tramos.reduce((suma, metros) => suma + metros, 0)
  for (let i = 0; i < ultimo && fraccion < 1; i++) {
    if (faltan < tramos[i]) {
      const { lat, lng } = camino[i]
      const parte = faltan / tramos[i]
      const siguiente = camino[i + 1]
      return { lugar: latLng(lat + (siguiente.lat - lat) * parte, lng + (siguiente.lng - lng) * parte), vertice: i }
    }
    faltan -= tramos[i]
  }
  return { lugar: camino[ultimo], vertice: ultimo - 1 }
}

/** El ícono mira a la derecha. Hacia la izquierda se refleja, para que la moto no quede de cabeza. */
function haciaDonde(x: number, y: number): string {
  return x < 0 ? `scaleX(-1) rotate(${Math.atan2(y, -x)}rad)` : `rotate(${Math.atan2(y, x)}rad)`
}

export default MotoEnRuta

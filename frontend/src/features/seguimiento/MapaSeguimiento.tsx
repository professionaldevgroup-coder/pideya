import { icon, type LatLngTuple } from 'leaflet'
import { useRef, useState } from 'react'
import { MapContainer, Marker, Polyline, TileLayer } from 'react-leaflet'
import 'leaflet/dist/leaflet.css'
import marcadorCliente from '../../assets/icons/marcador-cliente.png'
import marcadorRestaurante from '../../assets/icons/marcador-restaurante.png'
import type { Punto } from '../restaurantes/restaurantesApi.ts'
import MotoEnRuta from './MotoEnRuta.tsx'
import type { PosicionResponse } from './seguimientoApi.ts'

interface MapaSeguimientoProps {
  restaurante: Punto
  destino: Punto
  ruta: Punto[]
  posicion: PosicionResponse | null
}

const ICONO_RESTAURANTE = icon({ iconUrl: marcadorRestaurante, iconSize: [40, 40], iconAnchor: [20, 40] })
const ICONO_CLIENTE = icon({ iconUrl: marcadorCliente, iconSize: [40, 40], iconAnchor: [20, 40] })

/** Muestra toda la ruta al abrirse y después no se mueve solo, para que el cliente lo pueda acercar. */
function MapaSeguimiento({ restaurante, destino, ruta, posicion }: MapaSeguimientoProps) {
  const [sinFondo, setSinFondo] = useState(false)
  const hayFondo = useRef(false)
  const linea = ruta.map(coordenadas)

  return (
    <>
      {sinFondo && (
        <p className="seguimiento-aviso">No pudimos cargar el mapa de fondo. Tu pedido sigue en camino.</p>
      )}
      <MapContainer bounds={[...linea, coordenadas(restaurante), coordenadas(destino)]}
        boundsOptions={{ padding: [40, 40] }} className="seguimiento-mapa">
        <TileLayer
          url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
          attribution='&copy; colaboradores de <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          eventHandlers={{
            loading: () => {
              hayFondo.current = false
            },
            tileload: () => {
              hayFondo.current = true
              setSinFondo(false)
            },
            tileerror: () => setSinFondo(!hayFondo.current),
          }}
        />
        <Polyline positions={linea} className="seguimiento-ruta" interactive={false} />
        <Marker position={coordenadas(restaurante)} icon={ICONO_RESTAURANTE} alt="Restaurante" />
        <Marker position={coordenadas(destino)} icon={ICONO_CLIENTE} alt="Tu dirección" />
        {posicion?.punto && posicion.tramo !== null && (
          <MotoEnRuta ruta={ruta} punto={posicion.punto} tramo={posicion.tramo} />
        )}
      </MapContainer>
    </>
  )
}

function coordenadas({ latitud, longitud }: Punto): LatLngTuple {
  return [latitud, longitud]
}

export default MapaSeguimiento

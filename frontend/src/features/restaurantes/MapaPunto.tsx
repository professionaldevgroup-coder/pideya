import { icon } from 'leaflet'
import { MapContainer, Marker, TileLayer, useMapEvents } from 'react-leaflet'
import 'leaflet/dist/leaflet.css'
import type { Punto } from './restaurantesApi.ts'

const MEDELLIN: [number, number] = [6.2442, -75.5812]

interface MapaPuntoProps {
  punto: Punto | null
  icono: string
  onCambio: (punto: Punto) => void
}

function Seleccion({ onCambio }: { onCambio: (punto: Punto) => void }) {
  useMapEvents({
    click: (evento) => onCambio({ latitud: evento.latlng.lat, longitud: evento.latlng.wrap().lng }),
  })
  return null
}

function MapaPunto({ punto, icono, onCambio }: MapaPuntoProps) {
  const posicion: [number, number] | null = punto ? [punto.latitud, punto.longitud] : null

  return (
    <MapContainer center={posicion ?? MEDELLIN} zoom={posicion ? 17 : 13} className="restaurantes-mapa">
      <TileLayer
        url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
        attribution='&copy; colaboradores de <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
      />
      <Seleccion onCambio={onCambio} />
      {posicion && (
        <Marker position={posicion} icon={icon({ iconUrl: icono, iconSize: [40, 40], iconAnchor: [20, 40] })} />
      )}
    </MapContainer>
  )
}

export default MapaPunto

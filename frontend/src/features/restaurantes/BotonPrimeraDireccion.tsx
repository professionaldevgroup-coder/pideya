import { Link } from 'react-router'

function BotonPrimeraDireccion() {
  return (
    <Link className="restaurantes-boton" to="/cliente/direcciones?nueva">
      Registrar mi primera dirección
    </Link>
  )
}

export default BotonPrimeraDireccion

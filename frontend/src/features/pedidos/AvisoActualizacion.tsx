interface AvisoActualizacionProps {
  error: string
  hayDatos: boolean
  onReintentar: () => void
}

/** Si ya había datos en pantalla se conservan, y se dice que pueden estar desactualizados. */
function AvisoActualizacion({ error, hayDatos, onReintentar }: AvisoActualizacionProps) {
  return (
    <div className="pedido-aviso">
      <p className="acceso-error" role="alert">
        {error}
        {hayDatos && ' Lo que ves puede estar desactualizado. Lo intentaremos de nuevo en unos segundos.'}
      </p>
      <button type="button" className="secundario" onClick={onReintentar}>Reintentar</button>
    </div>
  )
}

export default AvisoActualizacion

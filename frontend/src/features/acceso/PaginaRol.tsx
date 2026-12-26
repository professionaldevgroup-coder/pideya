import Encabezado from './Encabezado.tsx'

interface PaginaRolProps {
  titulo: string
  descripcion: string
  imagen: string
}

function PaginaRol({ titulo, descripcion, imagen }: PaginaRolProps) {
  return (
    <>
      <Encabezado />
      <main className="acceso">
        <img src={imagen} alt="" width={96} height={96} />
        <h1>{titulo}</h1>
        <p>{descripcion}</p>
      </main>
    </>
  )
}

export default PaginaRol

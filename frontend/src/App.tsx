import { Navigate, Route, Routes } from 'react-router'
import logo from './assets/icons/logo.png'
import marcadorCliente from './assets/icons/marcador-cliente.png'
import marcadorRestaurante from './assets/icons/marcador-restaurante.png'
import InicioSesionPage from './features/acceso/InicioSesionPage.tsx'
import PaginaRol from './features/acceso/PaginaRol.tsx'
import PerfilPage from './features/acceso/PerfilPage.tsx'
import RecuperarContrasenaPage from './features/acceso/RecuperarContrasenaPage.tsx'
import RegistroPage from './features/acceso/RegistroPage.tsx'
import RestablecerContrasenaPage from './features/acceso/RestablecerContrasenaPage.tsx'
import RutaProtegida from './features/acceso/RutaProtegida.tsx'
import RutaSinSesion from './features/acceso/RutaSinSesion.tsx'
import SesionProvider from './features/acceso/SesionProvider.tsx'
import './features/acceso/acceso.css'
import InicioPage from './features/salud/InicioPage.tsx'

function RutasConSesion() {
  return (
    <SesionProvider>
      <Routes>
        <Route path="/ingresar" element={<RutaSinSesion><InicioSesionPage /></RutaSinSesion>} />
        <Route path="/registro" element={<RutaSinSesion><RegistroPage /></RutaSinSesion>} />
        <Route path="/recuperar-contrasena" element={<RutaSinSesion><RecuperarContrasenaPage /></RutaSinSesion>} />
        <Route path="/restablecer-contrasena" element={<RestablecerContrasenaPage />} />
        <Route path="/perfil" element={<RutaProtegida><PerfilPage /></RutaProtegida>} />
        <Route
          path="/cliente"
          element={
            <RutaProtegida rol="CLIENTE">
              <PaginaRol titulo="¿Qué quieres pedir hoy?" imagen={marcadorCliente}
                descripcion="Aquí podrás buscar restaurantes, pedir y seguir tu domicilio." />
            </RutaProtegida>
          }
        />
        <Route
          path="/restaurante"
          element={
            <RutaProtegida rol="RESTAURANTE">
              <PaginaRol titulo="Tu restaurante" imagen={marcadorRestaurante}
                descripcion="Aquí podrás gestionar tu menú, tu horario y tus pedidos." />
            </RutaProtegida>
          }
        />
        <Route
          path="/administracion"
          element={
            <RutaProtegida rol="ADMINISTRADOR">
              <PaginaRol titulo="Administración" imagen={logo}
                descripcion="Aquí podrás gestionar restaurantes, usuarios, cupones y tarifas." />
            </RutaProtegida>
          }
        />
        <Route path="*" element={<Navigate to="/ingresar" replace />} />
      </Routes>
    </SesionProvider>
  )
}

function App() {
  return (
    <Routes>
      <Route path="/salud" element={<InicioPage />} />
      <Route path="*" element={<RutasConSesion />} />
    </Routes>
  )
}

export default App

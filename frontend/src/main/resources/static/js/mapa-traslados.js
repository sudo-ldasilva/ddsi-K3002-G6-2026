
  // Colores de los tokens de diseño (con respaldo por si Tailwind todavía no los generó)
  const css = getComputedStyle(document.documentElement)
  const token = (nombre, respaldo) => css.getPropertyValue(`--color-${nombre}`).trim() || respaldo
  const PRIMARIO = token('primario', '#174e49')
  const TINTA = token('tinta', '#222321')
  const ACENTO = token('acento', '#a94f16')
  const FONDO = token('fondo', '#fbfaf7')
// Mapa de camiones en recorrido (seguimiento del donante y entregas de la entidad).
// Usa window.TRASLADOS = [{id, latitud, longitud, camion, detalle}] y se sincroniza
// con la lista de la izquierda (data-seleccion-grupo="traslados", ver panel.js).
document.addEventListener('DOMContentLoaded', () => {
  const contenedor = document.getElementById('mapa-traslados')
  if (!contenedor || typeof L === 'undefined') return

  const traslados = window.TRASLADOS || []
  const centro = (contenedor.dataset.centro || '-34.64,-58.41').split(',').map(Number)
  const mapa = L.map(contenedor, { scrollWheelZoom: true }).setView(centro, Number(contenedor.dataset.zoom || 12))
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
  })
    .on('load', () => quitarCarga())
    .on('tileerror', () => setTimeout(quitarCarga, 1500))
    .addTo(mapa)
  // Aviso de carga (skeleton) hasta que llegan los mosaicos del mapa
  function quitarCarga() {
    contenedor.parentElement.querySelectorAll('[data-cargando-mapa]').forEach((el) => el.remove())
  }
  setTimeout(quitarCarga, 8000)

  const icono = (seleccionado) => {
    const tam = seleccionado ? 44 : 38
    const svg = seleccionado ? 25 : 21
    return L.divIcon({
      className: '',
      iconSize: [tam, tam],
      iconAnchor: [tam / 2, tam / 2],
      html: `<div style="width:${tam}px;height:${tam}px;display:flex;align-items:center;justify-content:center;border:3px solid ${FONDO};border-radius:9px;background:${seleccionado ? TINTA : PRIMARIO};">
        <svg viewBox="0 0 24 24" width="${svg}" height="${svg}" fill="none" stroke="white" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M3 6h11v11H3zM14 10h4l3 3v4h-7z"/><circle cx="7" cy="18" r="2"/><circle cx="18" cy="18" r="2"/>
        </svg></div>`,
    })
  }

  const tooltip = (t) => {
    const div = document.createElement('div')
    const titulo = document.createElement('strong')
    titulo.textContent = t.camion
    div.append(titulo, document.createElement('br'), t.detalle)
    return div
  }

  const marcadores = new Map()
  traslados.forEach((t) => {
    const marcador = L.marker([t.latitud, t.longitud], { icon: icono(false) })
      .addTo(mapa)
      .bindTooltip(tooltip(t), { direction: 'top', offset: [0, -22] })
      .on('click', () => window.seleccionar?.('traslados', t.id))
    marcadores.set(t.id, marcador)
  })

  const marcar = (id) => {
    marcadores.forEach((m, key) => {
      const activo = key === id
      m.setIcon(icono(activo))
      m.setZIndexOffset(activo ? 1000 : 0)
      if (activo) mapa.panTo(m.getLatLng())
    })
  }
  document.addEventListener('seleccion', (e) => {
    if (e.detail.grupo === 'traslados') marcar(e.detail.id)
  })
  const inicial = document.querySelector('[data-seleccion-grupo="traslados"] .seleccionado')
  if (inicial) marcar(inicial.dataset.seleccion)
})

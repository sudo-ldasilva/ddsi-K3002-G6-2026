// Mapa de depósitos ("Quiero donar"): un punto por depósito y el listado lateral sincronizado.
// Datos en window.DEPOSITOS = [{id, nombre, direccion, latitud, longitud}] (ver fragments/depositos.html).
document.addEventListener('DOMContentLoaded', () => {
  const contenedor = document.getElementById('mapa-depositos')
  if (!contenedor || typeof L === 'undefined') return

  // Colores de los tokens de diseño (con respaldo por si Tailwind todavía no los generó)
  const css = getComputedStyle(document.documentElement)
  const token = (nombre, respaldo) => css.getPropertyValue(`--color-${nombre}`).trim() || respaldo
  const PRIMARIO = token('primario', '#174e49')
  const ACENTO = token('acento', '#a94f16')
  const FONDO = token('fondo', '#fbfaf7')

  const aNumero = (v) => (v === null || v === undefined || v === '' ? NaN : Number(v))
  const depositos = (window.DEPOSITOS || [])
    .map((d) => ({ ...d, latitud: aNumero(d.latitud), longitud: aNumero(d.longitud) }))
    .filter((d) => Number.isFinite(d.latitud) && Number.isFinite(d.longitud))

  // Sin zoom con la rueda: el mapa está en páginas largas y robaría el scroll (se usa + / -).
  const mapa = L.map(contenedor, { scrollWheelZoom: false }).setView([-34.62, -58.44], 11)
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

  const tooltip = (d) => {
    const div = document.createElement('div')
    const nombre = document.createElement('strong')
    nombre.textContent = d.nombre || 'Depósito'
    div.append(nombre, document.createElement('br'), d.direccion || '')
    return div
  }

  const items = document.querySelectorAll('[data-deposito]')
  const marcadores = new Map()

  const seleccionar = (id, desdeMapa) => {
    id = String(id)
    marcadores.forEach((m, key) => {
      const activo = key === id
      m.setStyle({ fillColor: activo ? ACENTO : PRIMARIO })
      m.setRadius(activo ? 12 : 9)
      if (activo) {
        m.bringToFront()
        m.openTooltip()
        if (!desdeMapa) mapa.flyTo(m.getLatLng(), Math.max(mapa.getZoom(), 13), { duration: 0.5 })
      }
    })
    items.forEach((item) => {
      const activo = item.dataset.deposito === id
      item.classList.toggle('deposito-activo', activo)
      item.setAttribute('aria-pressed', String(activo))
      if (activo && desdeMapa) item.scrollIntoView({ block: 'nearest', behavior: 'smooth' })
    })
  }

  depositos.forEach((d) => {
    const marcador = L.circleMarker([d.latitud, d.longitud], {
      radius: 9,
      color: FONDO,
      weight: 3,
      fillColor: PRIMARIO,
      fillOpacity: 1,
    })
      .addTo(mapa)
      .bindTooltip(tooltip(d), { direction: 'top', offset: [0, -8] })
      .on('click', () => seleccionar(d.id, true))
    marcadores.set(String(d.id), marcador)
  })

  const encuadrarEn = (puntos) => {
    if (puntos.length > 1) mapa.fitBounds(L.latLngBounds(puntos), { padding: [40, 40] })
    else if (puntos.length === 1) mapa.setView(puntos[0], 14)
  }
  const encuadrar = () => encuadrarEn(depositos.map((d) => [d.latitud, d.longitud]))
  encuadrar()

  // Los estilos (Tailwind) pueden terminar de aplicarse después de crear el mapa y cambiar su tamaño:
  // mientras el usuario no haya interactuado, se recalcula el tamaño y se vuelve a encuadrar.
  let interactuo = false
  mapa.on('mousedown touchstart', () => { interactuo = true })
  new ResizeObserver(() => {
    mapa.invalidateSize()
    if (!interactuo) encuadrar()
  }).observe(contenedor)

  items.forEach((item) => item.addEventListener('click', () => {
    interactuo = true
    seleccionar(item.dataset.deposito, false)
  }))

  // Buscador por nombre o dirección (solo donde el fragmento se usa con buscador)
  const buscador = document.getElementById('buscar-deposito')
  const contador = document.getElementById('contador-depositos')
  const vacio = document.getElementById('depositos-vacio')
  const normalizar = (t) => (t || '').toLocaleLowerCase('es').normalize('NFD').replace(/[̀-ͯ]/g, '')

  const filtrar = () => {
    const texto = normalizar(buscador?.value.trim())
    const visibles = []
    let total = 0
    document.querySelectorAll('#lista-depositos > li').forEach((li) => {
      const coincide = !texto || normalizar(li.dataset.texto).includes(texto)
      li.hidden = !coincide
      if (coincide) total++
      const id = li.querySelector('[data-deposito]')?.dataset.deposito
      const marcador = marcadores.get(id)
      if (!marcador) return
      if (coincide) {
        marcador.addTo(mapa)
        visibles.push(marcador.getLatLng())
      } else {
        marcador.remove()
      }
    })
    if (contador) contador.textContent = `${total} ${total === 1 ? 'depósito' : 'depósitos'}`
    if (vacio) vacio.hidden = total > 0
    encuadrarEn(visibles)
  }
  buscador?.addEventListener('input', () => { interactuo = true; filtrar() })
})

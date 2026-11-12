
  // Colores de los tokens de diseño (con respaldo por si Tailwind todavía no los generó)
  const css = getComputedStyle(document.documentElement)
  const token = (nombre, respaldo) => css.getPropertyValue(`--color-${nombre}`).trim() || respaldo
  const PRIMARIO = token('primario', '#174e49')
  const TINTA = token('tinta', '#222321')
  const ACENTO = token('acento', '#a94f16')
  const FONDO = token('fondo', '#fbfaf7')
// Mapa de depósitos ("Quiero donar"): un punto por depósito y el listado lateral sincronizado.
// Datos en window. DEPOSITOS = [{id, nombre, direccion, latitud, longitud}] (ver fragments/depositos.html).
document.addEventListener('DOMContentLoaded', () => {
  const contenedor = document.getElementById('mapa-depositos')
  if (!contenedor || typeof L === 'undefined') return

  const depositos = (window.DEPOSITOS || []).filter((d) => d.latitud != null && d.longitud != null)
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
    nombre.textContent = d.nombre
    div.append(nombre, document.createElement('br'), d.direccion || '')
    return div
  }

  const marcadores = new Map()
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

  const encuadrar = () => {
    if (depositos.length > 1) {
      mapa.fitBounds(L.latLngBounds(depositos.map((d) => [d.latitud, d.longitud])), { padding: [40, 40] })
    } else if (depositos.length === 1) {
      mapa.setView([depositos[0].latitud, depositos[0].longitud], 14)
    }
  }
  encuadrar()

  // Los estilos (Tailwind) pueden terminar de aplicarse después de crear el mapa y cambiar su tamaño:
  // mientras el usuario no haya interactuado, se recalcula el tamaño y se vuelve a encuadrar.
  let interactuo = false
  mapa.on('mousedown touchstart wheel', () => { interactuo = true })
  new ResizeObserver(() => {
    mapa.invalidateSize()
    if (!interactuo) encuadrar()
  }).observe(contenedor)

  const items = document.querySelectorAll('[data-deposito]')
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

  items.forEach((item) => item.addEventListener('click', () => {
    interactuo = true
    seleccionar(item.dataset.deposito, false)
  }))
  // Buscador por zona y filtro por tipo de bien (solo en la página /depositos)
  const buscador = document.getElementById('buscar-deposito')
  const filtroTipo = document.getElementById('filtro-tipo-bien')
  const contador = document.getElementById('contador-depositos')
  const vacio = document.getElementById('depositos-vacio')
  const normalizar = (t) => (t || '').toLocaleLowerCase('es').normalize('NFD').replace(/[̀-ͯ]/g, '')

  const filtrar = () => {
    const texto = normalizar(buscador?.value.trim())
    const tipo = filtroTipo?.querySelector('[aria-pressed="true"]')?.dataset.valor || ''
    const visibles = []
    document.querySelectorAll('#lista-depositos > li').forEach((li) => {
      const coincide = (!texto || normalizar(li.dataset.texto).includes(texto)) &&
          (!tipo || (li.dataset.tipos || '').includes(`|${tipo}|`))
      li.hidden = !coincide
      const id = li.querySelector('[data-deposito]')?.dataset.deposito
      const marcador = marcadores.get(id)
      if (marcador) {
        if (coincide) marcador.addTo(mapa)
        else marcador.remove()
      }
      if (coincide && marcador) visibles.push(marcador.getLatLng())
    })
    const total = document.querySelectorAll('#lista-depositos > li:not([hidden])').length
    if (contador) contador.textContent = `${total} ${total === 1 ? 'depósito' : 'depósitos'}`
    if (vacio) vacio.hidden = total > 0
    if (visibles.length > 1) mapa.fitBounds(L.latLngBounds(visibles), { padding: [40, 40] })
    else if (visibles.length === 1) mapa.setView(visibles[0], 14)
  }
  buscador?.addEventListener('input', () => { interactuo = true; filtrar() })
  filtroTipo?.addEventListener('click', (e) => {
    const chip = e.target.closest('.chip')
    if (!chip) return
    filtroTipo.querySelectorAll('.chip').forEach((c) => c.setAttribute('aria-pressed', String(c === chip)))
    interactuo = true
    filtrar()
  })
})

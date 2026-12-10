// Mapa de donaciones en recorrido (seguimiento del donante y entregas de la entidad).
// Usa window.TRASLADOS = [{id, latitud, longitud, camion, detalle, recorrido: [punto], camionEn: punto|null}]
// donde punto = {orden, nombre, direccion, latitud, longitud, visitada} (orden 0 = depósito).
// Siempre se ven los destinos; de la donación seleccionada se dibuja su recorrido (del depósito hasta su
// parada, sin las posteriores) y el camión en la última parada visitada. Se sincroniza con la lista de la
// izquierda (data-seleccion-grupo="traslados", ver panel.js).
document.addEventListener('DOMContentLoaded', () => {
  const contenedor = document.getElementById('mapa-traslados')
  if (!contenedor || typeof L === 'undefined') return

  // Colores de los tokens de diseño (con respaldo por si Tailwind todavía no los generó)
  const css = getComputedStyle(document.documentElement)
  const token = (nombre, respaldo) => css.getPropertyValue(`--color-${nombre}`).trim() || respaldo
  const PRIMARIO = token('primario', '#174e49')
  const ACENTO = token('acento', '#c2562b')
  const TINTA = token('tinta', '#222321')
  const TENUE = token('tinta-tenue', '#77766f')
  const FONDO = token('fondo', '#fbfaf7')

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

  // Varias donaciones pueden ir a la misma dirección (mismas coordenadas): sus marcadores quedarían uno encima
  // del otro y solo se vería uno. Se abren en círculo con un desplazamiento fijo en píxeles (no en metros), así
  // siguen separados a cualquier zoom y cada marcador conserva su posición geográfica real.
  const SIN_DESPLAZAMIENTO = { dx: 0, dy: 0 }
  const claveCoordenadas = (t) => `${Number(t.latitud).toFixed(4)},${Number(t.longitud).toFixed(4)}`
  const desplazamientos = new Map()
  const grupos = new Map()
  ;(window.TRASLADOS || []).forEach((t) => {
    const clave = claveCoordenadas(t)
    if (!grupos.has(clave)) grupos.set(clave, [])
    grupos.get(clave).push(t)
  })
  grupos.forEach((grupo) => {
    if (grupo.length < 2) return
    const radio = Math.max(30, (grupo.length * 36) / (2 * Math.PI)) // separación mínima de ~36 px entre marcadores
    grupo.forEach((t, i) => {
      const angulo = (2 * Math.PI * i) / grupo.length - Math.PI / 2
      desplazamientos.set(t.id, { dx: Math.round(radio * Math.cos(angulo)), dy: Math.round(radio * Math.sin(angulo)) })
    })
  })
  const desplazamientoDe = (id) => desplazamientos.get(id) || SIN_DESPLAZAMIENTO

  const SVG_CAMION = (tam) => `<svg viewBox="0 0 24 24" width="${tam}" height="${tam}" fill="none" stroke="white" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <path d="M3 6h11v11H3zM14 10h4l3 3v4h-7z"/><circle cx="7" cy="18" r="2"/><circle cx="18" cy="18" r="2"/></svg>`

  // Camión: ubicación real (última parada visitada)
  const iconoCamion = (seleccionado, d = SIN_DESPLAZAMIENTO) => {
    const tam = seleccionado ? 44 : 38
    return L.divIcon({
      className: '',
      iconSize: [tam, tam],
      iconAnchor: [tam / 2 - d.dx, tam / 2 - d.dy],
      html: `<div style="width:${tam}px;height:${tam}px;display:flex;align-items:center;justify-content:center;border:3px solid ${FONDO};border-radius:9px;background:${seleccionado ? TINTA : PRIMARIO};box-shadow:0 2px 6px rgba(0,0,0,.25);">
        ${SVG_CAMION(seleccionado ? 25 : 21)}</div>`,
    })
  }

  // Destino de la donación (pin)
  const iconoDestino = (seleccionado, d = SIN_DESPLAZAMIENTO) => {
    const tam = seleccionado ? 34 : 26
    return L.divIcon({
      className: '',
      iconSize: [tam, tam],
      iconAnchor: [tam / 2 - d.dx, tam - d.dy],
      html: `<svg viewBox="0 0 24 24" width="${tam}" height="${tam}" aria-hidden="true">
        <path d="M12 22s7-6.2 7-12a7 7 0 1 0-14 0c0 5.8 7 12 7 12Z" fill="${seleccionado ? ACENTO : PRIMARIO}" stroke="${FONDO}" stroke-width="1.6"/>
        <circle cx="12" cy="10" r="2.6" fill="${FONDO}"/></svg>`,
    })
  }

  // Depósito y paradas intermedias: círculo con "D" o el número de parada
  const iconoParada = (p) => {
    const relleno = p.visitada ? PRIMARIO : FONDO
    const texto = p.visitada ? FONDO : TINTA
    return L.divIcon({
      className: '',
      iconSize: [26, 26],
      iconAnchor: [13, 13],
      html: `<div style="width:26px;height:26px;display:flex;align-items:center;justify-content:center;border:2px solid ${PRIMARIO};border-radius:50%;background:${relleno};color:${texto};font:700 12px/1 system-ui,sans-serif;">${p.orden === 0 ? 'D' : p.orden}</div>`,
    })
  }

  // Tooltips armados con nodos (los nombres vienen de los servicios: no se interpretan como HTML)
  const tooltip = (titulo, ...lineas) => {
    const div = document.createElement('div')
    const fuerte = document.createElement('strong')
    fuerte.textContent = titulo
    div.append(fuerte)
    lineas.filter(Boolean).forEach((l) => div.append(document.createElement('br'), l))
    return div
  }
  const etiquetaPunto = (p) => (p.orden === 0 ? 'Depósito' : `Parada ${p.orden}: ${p.nombre || ''}`)
  const estadoPunto = (p) => (p.orden === 0 ? 'Punto de partida' : p.visitada ? 'Visitada' : 'Pendiente')
  const coordenadas = (p) => [p.latitud, p.longitud]

  // Destinos: siempre visibles y seleccionables
  const destinos = new Map()
  traslados.forEach((t) => {
    const conRecorrido = (t.recorrido || []).length > 0
    const d = desplazamientoDe(t.id)
    const marcador = L.marker([t.latitud, t.longitud], { icon: conRecorrido ? iconoDestino(false, d) : iconoCamion(false, d) })
      .addTo(mapa)
      .bindTooltip(tooltip(conRecorrido ? 'Destino de tu donación' : t.camion, t.detalle), { direction: 'top', offset: [d.dx, d.dy - 22] })
      .on('click', () => window.seleccionar?.('traslados', t.id))
    destinos.set(t.id, { marcador, conRecorrido })
  })

  // Capa con el recorrido de la donación seleccionada
  let capaRecorrido = null

  const dibujarRecorrido = (t) => {
    if (capaRecorrido) capaRecorrido.remove()
    capaRecorrido = L.layerGroup().addTo(mapa)
    const puntos = t.recorrido || []
    if (puntos.length === 0) return null

    // Tramos: llenos si el camión ya llegó a la parada siguiente, punteados si todavía no
    for (let i = 1; i < puntos.length; i++) {
      const hecho = puntos[i].visitada
      L.polyline([coordenadas(puntos[i - 1]), coordenadas(puntos[i])], {
        color: hecho ? PRIMARIO : TENUE,
        weight: hecho ? 5 : 4,
        opacity: hecho ? 0.9 : 0.8,
        dashArray: hecho ? null : '8 8',
      }).addTo(capaRecorrido)
    }

    // Depósito y paradas previas (el destino ya tiene su pin)
    puntos.slice(0, -1).forEach((p) => {
      L.marker(coordenadas(p), { icon: iconoParada(p), keyboard: false })
        .bindTooltip(tooltip(etiquetaPunto(p), p.direccion, estadoPunto(p)), { direction: 'top', offset: [0, -14] })
        .addTo(capaRecorrido)
    })

    // Camión en su ubicación real (si está en la misma parada que otro marcador, queda por encima)
    if (t.camionEn) {
      const lugar = t.camionEn.orden === 0 ? 'En el depósito' : `Última parada visitada: ${t.camionEn.nombre || ''}`
      L.marker(coordenadas(t.camionEn), { icon: iconoCamion(true), zIndexOffset: 2000, keyboard: false })
        .bindTooltip(tooltip(t.camion, lugar), { direction: 'top', offset: [0, -24] })
        .addTo(capaRecorrido)
    }
    return L.latLngBounds(puntos.map(coordenadas))
  }

  const marcar = (id) => {
    let encuadre = null
    destinos.forEach(({ marcador, conRecorrido }, key) => {
      const activo = key === id
      const d = desplazamientoDe(key)
      marcador.setIcon(conRecorrido ? iconoDestino(activo, d) : iconoCamion(activo, d))
      marcador.setZIndexOffset(activo ? 1000 : 0)
      if (activo && !conRecorrido) encuadre = marcador.getLatLng()
    })
    const t = traslados.find((x) => x.id === id)
    const limites = t ? dibujarRecorrido(t) : null
    if (limites && limites.isValid()) mapa.fitBounds(limites, { padding: [60, 60], maxZoom: 15 })
    else if (encuadre) mapa.panTo(encuadre)
  }

  document.addEventListener('seleccion', (e) => {
    if (e.detail.grupo === 'traslados') marcar(e.detail.id)
  })
  const inicial = document.querySelector('[data-seleccion-grupo="traslados"] .seleccionado')
  if (inicial) marcar(inicial.dataset.seleccion)
  else if (traslados.length > 0) marcar(traslados[0].id)
})

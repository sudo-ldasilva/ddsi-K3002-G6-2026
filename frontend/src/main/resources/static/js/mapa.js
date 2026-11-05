// Mapa público de donaciones entregadas (Leaflet + OpenStreetMap).
// Los datos los inyecta Thymeleaf en window.DONACIONES_MAPA (ver mapa-de-donaciones.html).
document.addEventListener('DOMContentLoaded', () => {
  const contenedor = document.getElementById('mapa')
  if (!contenedor || typeof L === 'undefined') return

  const donaciones = (window.DONACIONES_MAPA || []).filter((d) => d.latitud != null && d.longitud != null)
  const mapa = L.map(contenedor, { scrollWheelZoom: true }).setView([-34.64, -58.42], 11)
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
  }).addTo(mapa)

  const texto = (id, valor) => {
    const el = document.getElementById(id)
    if (el) el.textContent = valor ?? ''
  }

  const marcadores = new Map()
  const seleccionar = (id) => {
    marcadores.forEach((marcador, key) => {
      const activo = key === id
      marcador.setStyle({ fillColor: activo ? '#222321' : '#174e49' })
      marcador.setRadius(activo ? 11 : 8)
    })
    const d = donaciones.find((x) => x.id === id)
    if (!d) return
    texto('detalle-cantidad', d.cantidad)
    texto('detalle-categoria', d.categoria)
    texto('detalle-entidad', d.entidad)
    texto('detalle-ubicacion', d.ubicacion)
    texto('detalle-fecha', d.fecha)
    texto('detalle-foto-etiqueta', d.etiquetaFoto)
  }

  const tooltip = (d) => {
    const div = document.createElement('div')
    const nombre = document.createElement('strong')
    nombre.textContent = d.entidad
    div.append(nombre, document.createElement('br'), d.cantidad)
    return div
  }

  donaciones.forEach((d) => {
    const marcador = L.circleMarker([d.latitud, d.longitud], {
      radius: 8,
      color: '#fbfaf7',
      weight: 3,
      fillColor: '#174e49',
      fillOpacity: 1,
    })
      .addTo(mapa)
      .bindTooltip(tooltip(d),{ direction: 'top', offset: [0, -8] })
      .on('click', () => seleccionar(d.id))
    marcadores.set(d.id, marcador)
  })

  if (donaciones.length) seleccionar(donaciones[0].id)
})

// Mapa público de donaciones entregadas (Leaflet + OpenStreetMap).
// Los datos los inyecta Thymeleaf en window.DONACIONES_MAPA (ver mapa-de-donaciones.html).
// Las entregas a una misma entidad (mismo punto) se agrupan en un solo marcador con su cantidad;
// al seleccionarlo, el panel lateral lista todas las entregas de esa entidad.
document.addEventListener('DOMContentLoaded', () => {
  const contenedor = document.getElementById('mapa')
  if (!contenedor || typeof L === 'undefined') return

  // Colores de los tokens de diseño (con respaldo por si Tailwind todavía no los generó)
  const css = getComputedStyle(document.documentElement)
  const token = (nombre, respaldo) => css.getPropertyValue(`--color-${nombre}`).trim() || respaldo
  const PRIMARIO = token('primario', '#174e49')
  const TINTA = token('tinta', '#222321')
  const FONDO = token('fondo', '#fbfaf7')

  const donaciones = (window.DONACIONES_MAPA || []).filter((d) => d.latitud != null && d.longitud != null)
  const mapa = L.map(contenedor, { scrollWheelZoom: true }).setView([-34.64, -58.42], 11)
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

  const $ = (id) => document.getElementById(id)
  const texto = (id, valor) => {
    const el = $(id)
    if (el) el.textContent = valor ?? ''
  }

  // Agrupa por entidad y punto (redondeado a ~1 m para tolerar diferencias mínimas de geocodificación)
  const grupos = new Map()
  donaciones.forEach((d) => {
    const clave = `${(d.entidad || '').trim().toLowerCase()}|${d.latitud.toFixed(5)}|${d.longitud.toFixed(5)}`
    if (!grupos.has(clave)) grupos.set(clave, { clave, entidad: d.entidad, latitud: d.latitud, longitud: d.longitud, entregas: [] })
    grupos.get(clave).entregas.push(d)
  })

  // Marcador redondo; si la entidad tiene más de una entrega muestra la cantidad
  const icono = (grupo, activo) => {
    const cantidad = grupo.entregas.length
    const tam = cantidad > 1 ? (activo ? 32 : 28) : activo ? 22 : 16
    const html =
      `<span style="display:flex;align-items:center;justify-content:center;width:${tam}px;height:${tam}px;` +
      `border-radius:9999px;border:3px solid ${FONDO};background:${activo ? TINTA : PRIMARIO};color:${FONDO};` +
      `font:700 12px/1 system-ui,sans-serif;box-shadow:0 1px 4px rgba(0,0,0,.35)">${cantidad > 1 ? cantidad : ''}</span>`
    return L.divIcon({ html, className: '', iconSize: [tam, tam], iconAnchor: [tam / 2, tam / 2] })
  }

  // Foto real de la entrega; si no hay o no carga, queda la etiqueta
  const foto = $('detalle-foto')
  const etiquetaFoto = $('detalle-foto-etiqueta')
  const mostrarFoto = (d) => {
    texto('detalle-foto-etiqueta', d.fotoUrl ? 'Cargando foto…' : d.etiquetaFoto)
    if (etiquetaFoto) etiquetaFoto.hidden = false
    if (!foto) return
    foto.hidden = true
    foto.onload = () => {
      foto.hidden = false
      if (etiquetaFoto) etiquetaFoto.hidden = true
    }
    foto.onerror = () => {
      foto.hidden = true
      texto('detalle-foto-etiqueta', 'No pudimos cargar la foto')
    }
    foto.alt = d.etiquetaFoto || ''
    if (d.fotoUrl) foto.src = d.fotoUrl
    else foto.removeAttribute('src')
  }

  const mostrarEntrega = (d) => {
    texto('detalle-cantidad', d.cantidad)
    texto('detalle-categoria', d.categoria)
    texto('detalle-entidad', d.entidad)
    texto('detalle-fecha', d.fecha)
    mostrarFoto(d)
    document.querySelectorAll('#grupo-lista button').forEach((b) => {
      const activo = b.dataset.id === d.id
      b.setAttribute('aria-pressed', String(activo))
      b.style.borderColor = activo ? PRIMARIO : ''
      b.style.background = activo ? 'rgba(23,78,73,.08)' : ''
    })
  }

  const marcadores = new Map()
  const seleccionarGrupo = (clave) => {
    const grupo = grupos.get(clave)
    if (!grupo) return
    marcadores.forEach((marcador, key) => {
      marcador.setIcon(icono(grupos.get(key), key === clave))
      marcador.setZIndexOffset(key === clave ? 1000 : 0)
    })

    const varias = grupo.entregas.length > 1
    texto('detalle-titulo', varias ? `${grupo.entregas.length} entregas en esta entidad` : 'Detalle de la entrega')
    const panel = $('grupo-entregas')
    const lista = $('grupo-lista')
    if (panel && lista) {
      panel.hidden = !varias
      lista.replaceChildren()
      texto('grupo-entidad', grupo.entidad)
      if (varias) {
        grupo.entregas.forEach((d) => {
          const boton = document.createElement('button')
          boton.type = 'button'
          boton.dataset.id = d.id
          boton.className =
            'flex w-full items-start justify-between gap-3 rounded-md border border-borde bg-white px-3 py-2 text-left text-sm hover:border-primario'
          const izquierda = document.createElement('span')
          const titulo = document.createElement('strong')
          titulo.className = 'block text-tinta-fuerte'
          titulo.textContent = d.cantidad
          const sub = document.createElement('span')
          sub.className = 'block text-xs text-tinta-suave'
          sub.textContent = d.categoria
          izquierda.append(titulo, sub)
          const fecha = document.createElement('span')
          fecha.className = 'shrink-0 text-xs text-tinta-tenue'
          fecha.textContent = d.fecha
          boton.append(izquierda, fecha)
          boton.addEventListener('click', () => mostrarEntrega(d))
          const item = document.createElement('li')
          item.append(boton)
          lista.append(item)
        })
      }
    }
    mostrarEntrega(grupo.entregas[0])
  }

  const tooltip = (grupo) => {
    const div = document.createElement('div')
    const nombre = document.createElement('strong')
    nombre.textContent = grupo.entidad
    const n = grupo.entregas.length
    div.append(nombre, document.createElement('br'), n > 1 ? `${n} entregas` : grupo.entregas[0].cantidad)
    return div
  }

  grupos.forEach((grupo, clave) => {
    const marcador = L.marker([grupo.latitud, grupo.longitud], { icon: icono(grupo, false), keyboard: true })
      .addTo(mapa)
      .bindTooltip(tooltip(grupo), { direction: 'top', offset: [0, -12] })
      .on('click', () => seleccionarGrupo(clave))
    marcadores.set(clave, marcador)
  })

  if (grupos.size) seleccionarGrupo(grupos.keys().next().value)
})

// Comportamiento común de los paneles (donante, entidad beneficiaria y administración).
// Todo se configura con atributos data-* en las plantillas:
//   data-abrir="id" / data-cerrar / data-dialogo   -> paneles laterales y diálogos
//   data-filtros="grupo" + data-filtro / data-busqueda / data-filtro-boton -> filtros de listados
//   data-item data-grupo="grupo" data-<campo>="valor" data-texto="..." -> elementos filtrables
//   data-seleccion-grupo / data-seleccion / data-detalle -> lista con detalle seleccionable
//   data-depende-de="idSelect" + option[data-padre] -> selects dependientes (categoría > subcategoría)
//   data-notif="id" -> notificaciones (marcar como leídas)
(() => {
  const rol = document.querySelector('[data-rol]')?.dataset.rol

  // ---------- Menú de usuario ----------
  const botonUsuario = document.querySelector('[data-menu-usuario]')
  const menuUsuario = document.getElementById('menu-usuario')
  botonUsuario?.addEventListener('click', () => {
    const abrir = menuUsuario.hidden
    menuUsuario.hidden = !abrir
    botonUsuario.setAttribute('aria-expanded', String(abrir))
  })
  document.addEventListener('mousedown', (e) => {
    if (menuUsuario && !menuUsuario.hidden && !menuUsuario.contains(e.target) && e.target !== botonUsuario) {
      menuUsuario.hidden = true
      botonUsuario.setAttribute('aria-expanded', 'false')
    }
  })

  // ---------- Menú hamburguesa (móvil) ----------
  const botonMenu = document.querySelector('[data-menu-panel]')
  const menuMovil = document.getElementById('menu-panel-movil')
  botonMenu?.addEventListener('click', () => {
    const abrir = menuMovil.hidden
    menuMovil.hidden = !abrir
    botonMenu.setAttribute('aria-expanded', String(abrir))
    botonMenu.setAttribute('aria-label', abrir ? 'Cerrar menú' : 'Abrir menú')
    botonMenu.querySelector('[data-icon-open]')?.toggleAttribute('hidden', abrir)
    botonMenu.querySelector('[data-icon-close]')?.toggleAttribute('hidden', !abrir)
    if (abrir) menuMovil.querySelector('a')?.focus()
  })

  // ---------- Paneles laterales y diálogos ----------
  const abrirDialogo = (id) => {
    const dialogo = document.getElementById(id)
    if (!dialogo) return
    if (menuUsuario) menuUsuario.hidden = true
    dialogo.hidden = false
    dialogo.querySelector('input:not([type=hidden]), select, textarea, button')?.focus()
  }
  const cerrarDialogo = (dialogo) => {
    if (dialogo) dialogo.hidden = true
  }
  document.addEventListener('click', (e) => {
    const abrir = e.target.closest('[data-abrir]')
    if (abrir) {
      e.preventDefault()
      abrirDialogo(abrir.dataset.abrir)
      return
    }
    const cerrar = e.target.closest('[data-cerrar]')
    if (cerrar) cerrarDialogo(cerrar.closest('[data-dialogo]'))
  })
  document.addEventListener('mousedown', (e) => {
    if (e.target.matches('[data-dialogo]')) cerrarDialogo(e.target)
  })
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') document.querySelectorAll('[data-dialogo]').forEach(cerrarDialogo)
    // Filas de tabla clickeables con teclado
    if ((e.key === 'Enter' || e.key === ' ') && e.target.matches('tr[data-abrir]')) {
      e.preventDefault()
      abrirDialogo(e.target.dataset.abrir)
    }
  })
  const abrirInicial = document.querySelector('[data-abrir-al-cargar]')
  if (abrirInicial) abrirDialogo(abrirInicial.dataset.abrirAlCargar)

  // ---------- Selects dependientes ----------
  const actualizarDependiente = (hijo, reiniciar) => {
    const padre = document.getElementById(hijo.dataset.dependeDe)
    if (!padre) return
    let primero = null
    hijo.querySelectorAll('option').forEach((opcion) => {
      const visible = !opcion.dataset.padre || !padre.value || opcion.dataset.padre === padre.value
      opcion.hidden = !visible
      opcion.disabled = !visible
      if (visible && !primero) primero = opcion
    })
    if (reiniciar || hijo.selectedOptions[0]?.disabled) hijo.value = primero ? primero.value : ''
  }
  document.querySelectorAll('select[data-depende-de]').forEach((hijo) => {
    document.getElementById(hijo.dataset.dependeDe)?.addEventListener('change', () => {
      actualizarDependiente(hijo, true)
      hijo.dispatchEvent(new Event('change', { bubbles: true }))
    })
    actualizarDependiente(hijo, false)
  })

  // ---------- Filtros de listados ----------
  const normalizar = (texto) => (texto || '').toLocaleLowerCase('es').normalize('NFD').replace(/[̀-ͯ]/g, '')

  const aplicarFiltros = (grupo) => {
    const controles = document.querySelector(`[data-filtros="${grupo}"]`)
    const criterios = {}
    let busqueda = ''
    if (controles) {
      controles.querySelectorAll('[data-filtro]').forEach((c) => {
        if (c.value) criterios[c.dataset.filtro] = c.value
      })
      controles.querySelectorAll('[data-filtro-boton][aria-pressed="true"]').forEach((b) => {
        if (b.dataset.valor) criterios[b.dataset.filtroBoton] = b.dataset.valor
      })
      busqueda = normalizar(controles.querySelector('[data-busqueda]')?.value.trim())
    }
    const visibles = new Set()
    document.querySelectorAll(`[data-item][data-grupo="${grupo}"]`).forEach((item) => {
      const coincide =
        Object.entries(criterios).every(([campo, valor]) => item.dataset[campo] === valor) &&
        (!busqueda || normalizar(item.dataset.texto || item.textContent).includes(busqueda))
      item.dataset.coincide = String(coincide)
      if (coincide) visibles.add(item.dataset.id || item)
    })
    const total = visibles.size
    document.querySelectorAll(`[data-contador="${grupo}"]`).forEach((c) => {
      c.textContent = `${total} ${total === 1 ? c.dataset.singular : c.dataset.plural}`
    })
    document.querySelectorAll(`[data-vacio="${grupo}"]`).forEach((v) => (v.hidden = total > 0))
    document.querySelectorAll(`[data-con-resultados="${grupo}"]`).forEach((v) => (v.hidden = total === 0))
    paginas.set(grupo, 1)
    paginar(grupo)
  }
  window.aplicarFiltros = aplicarFiltros

  // ---------- Paginación (listas y tablas) ----------
  // <div data-paginar="grupo" data-por-pagina="10"></div> dibuja "Mostrando 1–10 de 25" y Anterior / Siguiente.
  // Las filas de tabla y las tarjetas móviles del mismo elemento comparten data-id y cuentan como uno.
  const paginas = new Map()
  const paginar = (grupo) => {
    const items = [...document.querySelectorAll(`[data-item][data-grupo="${grupo}"]`)]
    const control = document.querySelector(`[data-paginar="${grupo}"]`)
    const ids = [...new Set(items.filter((i) => i.dataset.coincide !== 'false').map((i) => i.dataset.id))]
    if (!control) {
      items.forEach((i) => (i.hidden = i.dataset.coincide === 'false'))
      return
    }
    const porPagina = Number(control.dataset.porPagina || 10)
    const totalPaginas = Math.max(1, Math.ceil(ids.length / porPagina))
    const pagina = Math.min(paginas.get(grupo) || 1, totalPaginas)
    paginas.set(grupo, pagina)
    const enPagina = new Set(ids.slice((pagina - 1) * porPagina, pagina * porPagina))
    items.forEach((i) => (i.hidden = !enPagina.has(i.dataset.id)))
    const desde = ids.length ? (pagina - 1) * porPagina + 1 : 0
    const hasta = Math.min(pagina * porPagina, ids.length)
    control.className = 'paginacion'
    control.setAttribute('role', 'navigation')
    control.setAttribute('aria-label', 'Paginación')
    control.innerHTML = `<p aria-live="polite">Mostrando ${desde}–${hasta} de ${ids.length}</p>
      <div class="flex gap-2">
        <button type="button" data-pagina="anterior" ${pagina === 1 ? 'disabled' : ''}>Anterior</button>
        <span class="inline-flex items-center px-1">Página ${pagina} de ${totalPaginas}</span>
        <button type="button" data-pagina="siguiente" ${pagina === totalPaginas ? 'disabled' : ''}>Siguiente</button>
      </div>`
    control.hidden = ids.length === 0
  }
  document.addEventListener('click', (e) => {
    const boton = e.target.closest('[data-pagina]')
    if (!boton) return
    const grupo = boton.closest('[data-paginar]').dataset.paginar
    paginas.set(grupo, (paginas.get(grupo) || 1) + (boton.dataset.pagina === 'siguiente' ? 1 : -1))
    paginar(grupo)
    document.querySelector(`[data-paginar="${grupo}"] [data-pagina="${boton.dataset.pagina}"]`)?.focus()
  })
  document.querySelectorAll('[data-paginar]').forEach((c) => {
    if (!document.querySelector(`[data-filtros="${c.dataset.paginar}"]`)) paginar(c.dataset.paginar)
  })

  document.querySelectorAll('[data-filtros]').forEach((controles) => {
    const grupo = controles.dataset.filtros
    controles.addEventListener('input', () => aplicarFiltros(grupo))
    controles.addEventListener('change', () => aplicarFiltros(grupo))
    controles.querySelectorAll('[data-filtro-boton]').forEach((boton) => {
      boton.addEventListener('click', () => {
        controles.querySelectorAll(`[data-filtro-boton="${boton.dataset.filtroBoton}"]`).forEach((b) =>
          b.setAttribute('aria-pressed', String(b === boton)))
        aplicarFiltros(grupo)
      })
    })
    aplicarFiltros(grupo)
  })
  document.querySelectorAll('[data-limpiar]').forEach((boton) => {
    boton.addEventListener('click', () => {
      const grupo = boton.dataset.limpiar
      const controles = document.querySelector(`[data-filtros="${grupo}"]`)
      controles?.querySelectorAll('[data-filtro], [data-busqueda]').forEach((c) => (c.value = ''))
      controles?.querySelectorAll('[data-filtro-boton]').forEach((b) =>
        b.setAttribute('aria-pressed', String(!b.dataset.valor)))
      controles?.querySelectorAll('select[data-depende-de]').forEach((s) => actualizarDependiente(s, true))
      aplicarFiltros(grupo)
    })
  })

  // ---------- Lista con detalle seleccionable ----------
  const seleccionar = (grupo, id) => {
    document.querySelectorAll(`[data-seleccion-grupo="${grupo}"] [data-seleccion]`).forEach((b) => {
      const activo = b.dataset.seleccion === id
      b.classList.toggle('seleccionado', activo)
      b.setAttribute('aria-pressed', String(activo))
    })
    document.querySelectorAll(`[data-detalle-grupo="${grupo}"] [data-detalle]`).forEach((d) => {
      d.hidden = d.dataset.detalle !== id
    })
    document.dispatchEvent(new CustomEvent('seleccion', { detail: { grupo, id } }))
  }
  window.seleccionar = seleccionar
  document.querySelectorAll('[data-seleccion-grupo]').forEach((lista) => {
    const grupo = lista.dataset.seleccionGrupo
    lista.addEventListener('click', (e) => {
      const boton = e.target.closest('[data-seleccion]')
      if (boton) seleccionar(grupo, boton.dataset.seleccion)
    })
    const inicial = lista.dataset.inicial || lista.querySelector('[data-seleccion]')?.dataset.seleccion
    if (inicial) seleccionar(grupo, inicial)
  })

  // ---------- Notificaciones ----------
  const guardarLeida = (id, leida) => {
    const cuerpo = new URLSearchParams({ rol, leida: String(leida) })
    if (id) cuerpo.set('id', id)
    fetch('/panel/notificaciones', { method: 'POST', body: cuerpo }).catch(() => {})
  }
  const actualizarContadores = () => {
    const ids = new Set()
    const noLeidas = new Set()
    document.querySelectorAll('[data-notif]').forEach((n) => {
      ids.add(n.dataset.notif)
      if (n.classList.contains('notif-no-leida')) noLeidas.add(n.dataset.notif)
    })
    const cantidad = noLeidas.size
    document.querySelectorAll('[data-notif-contador]').forEach((c) => {
      c.textContent = cantidad
      c.hidden = cantidad === 0
    })
    document.querySelectorAll('[data-notif-resumen]').forEach((r) => {
      r.textContent = cantidad === 0 ? 'No tenés novedades sin leer' : `${cantidad} sin leer`
    })
    document.querySelectorAll('[data-notif-todas]').forEach((b) => (b.disabled = cantidad === 0))
    document.querySelectorAll('[data-notif-no-leidas]').forEach((s) => (s.textContent = cantidad ? ` (${cantidad})` : ''))
    document.querySelectorAll('[data-notif]').forEach((n) => (n.dataset.leida = String(!n.classList.contains('notif-no-leida'))))
    document.querySelectorAll('[data-filtros]').forEach((c) => aplicarFiltros(c.dataset.filtros))
  }
  const marcar = (id, leida) => {
    document.querySelectorAll(`[data-notif="${id}"]`).forEach((n) => n.classList.toggle('notif-no-leida', !leida))
  }
  document.addEventListener('click', (e) => {
    const notif = e.target.closest('[data-notif]')
    if (notif) {
      const leida = notif.dataset.notifModo === 'alternar' ? notif.classList.contains('notif-no-leida') : true
      marcar(notif.dataset.notif, leida)
      guardarLeida(notif.dataset.notif, leida)
      actualizarContadores()
    }
    if (e.target.closest('[data-notif-todas]')) {
      document.querySelectorAll('[data-notif]').forEach((n) => n.classList.remove('notif-no-leida'))
      guardarLeida(null, true)
      actualizarContadores()
      window.mostrarToast?.('Marcaste todas las notificaciones como leídas.')
    }
  })
  actualizarContadores()
})()

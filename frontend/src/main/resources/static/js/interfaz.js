// Componentes de interfaz compartidos por todo DonaTrack (páginas públicas y paneles).
// Todo se activa con atributos en las plantillas:
//   Toasts:        window.mostrarToast('Texto', 'exito' | 'error'); mensajes del servidor: [data-toast-inicial]
//   Confirmación:  <form data-confirmar="Texto" data-confirmar-titulo="Título" data-confirmar-boton="Confirmar">
//   Ayuda:         <input data-ayuda="Texto del tooltip">  -> ícono "?" junto a la etiqueta
//   Pistas:        <div data-pista="clave"> ... <button data-pista-cerrar> </div> (se muestran la primera vez)
//   Carga:         los formularios deshabilitan el botón y muestran un spinner al enviarse;
//                  data-cargando="Texto" cambia el texto del botón mientras se procesa.
(() => {
  const ICONO_OK = '<svg viewBox="0 0 20 20" width="20" height="20" fill="none" aria-hidden="true"><circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.6"/><path d="m6.5 10.5 2.3 2.3 4.7-5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>'
  const ICONO_ERROR = '<svg viewBox="0 0 20 20" width="20" height="20" fill="none" aria-hidden="true"><circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.6"/><path d="M10 6v5M10 13.8v.2" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>'
  const ICONO_ERROR_CAMPO = '<svg viewBox="0 0 16 16" width="16" height="16" fill="none" aria-hidden="true"><circle cx="8" cy="8" r="6.5" stroke="currentColor" stroke-width="1.4"/><path d="M8 4.8v4M8 10.9v.2" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/></svg>'
  const ICONO_CERRAR = '<svg viewBox="0 0 20 20" width="20" height="20" fill="none" aria-hidden="true"><path d="m5 5 10 10M15 5 5 15" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/></svg>'

  const leerPreferencia = (clave) => { try { return localStorage.getItem(clave) } catch { return null } }
  const guardarPreferencia = (clave, valor) => { try { localStorage.setItem(clave, valor) } catch { /* sin almacenamiento */ } }

  // ---------- Toasts ----------
  const contenedorToasts = document.createElement('div')
  contenedorToasts.id = 'toasts'
  document.body.append(contenedorToasts)

  const mostrarToast = (texto, tipo = 'exito') => {
    const toast = document.createElement('div')
    toast.className = `toast toast-${tipo}`
    toast.setAttribute('role', tipo === 'error' ? 'alert' : 'status')
    toast.setAttribute('aria-live', tipo === 'error' ? 'assertive' : 'polite')
    const mensaje = document.createElement('p')
    mensaje.textContent = texto
    const cerrar = document.createElement('button')
    cerrar.type = 'button'
    cerrar.setAttribute('aria-label', 'Cerrar aviso')
    cerrar.innerHTML = ICONO_CERRAR
    toast.insertAdjacentHTML('afterbegin', tipo === 'error' ? ICONO_ERROR : ICONO_OK)
    toast.append(mensaje, cerrar)
    contenedorToasts.append(toast)
    const quitar = () => toast.remove()
    cerrar.addEventListener('click', quitar)
    let temporizador = setTimeout(quitar, 5000)
    // Si el usuario está leyendo o tiene el foco en el toast, no lo cerramos de golpe
    toast.addEventListener('mouseenter', () => clearTimeout(temporizador))
    toast.addEventListener('mouseleave', () => { temporizador = setTimeout(quitar, 5000) })
    return toast
  }
  window.mostrarToast = mostrarToast
  document.querySelectorAll('[data-toast-inicial]').forEach((el) => {
    mostrarToast(el.textContent.trim(), el.dataset.tipo === 'error' ? 'error' : 'exito')
    el.remove()
  })

  // ---------- Modal de confirmación ----------
  const modal = document.createElement('div')
  modal.id = 'modal-confirmar'
  modal.hidden = true
  modal.innerHTML = `
    <div role="dialog" aria-modal="true" aria-labelledby="modal-confirmar-titulo" aria-describedby="modal-confirmar-texto"
         class="w-full max-w-[440px] rounded-xl border border-borde-fuerte bg-fondo p-6 shadow-xl">
      <h2 id="modal-confirmar-titulo" class="font-display text-2xl font-semibold text-tinta"></h2>
      <p id="modal-confirmar-texto" class="mt-3 text-base leading-6 text-tinta-suave"></p>
      <div class="mt-6 flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
        <button type="button" data-modal-cancelar class="rounded-lg border border-borde-control bg-white px-5 text-base font-bold text-tinta-media hover:border-primario">Cancelar</button>
        <button type="button" data-modal-confirmar class="rounded-lg border border-acento-oscuro bg-acento px-5 text-base font-bold text-white hover:bg-acento-oscuro">Confirmar</button>
      </div>
    </div>`
  document.body.append(modal)
  let alConfirmar = null
  let focoPrevio = null
  const cerrarModal = () => {
    modal.hidden = true
    alConfirmar = null
    focoPrevio?.focus()
  }
  const pedirConfirmacion = ({ titulo, texto, boton }, accion) => {
    focoPrevio = document.activeElement
    modal.querySelector('#modal-confirmar-titulo').textContent = titulo || '¿Confirmás esta acción?'
    modal.querySelector('#modal-confirmar-texto').textContent = texto || ''
    modal.querySelector('[data-modal-confirmar]').textContent = boton || 'Confirmar'
    alConfirmar = accion
    modal.hidden = false
    modal.querySelector('[data-modal-cancelar]').focus()
  }
  window.pedirConfirmacion = pedirConfirmacion
  modal.querySelector('[data-modal-cancelar]').addEventListener('click', cerrarModal)
  modal.querySelector('[data-modal-confirmar]').addEventListener('click', () => {
    const accion = alConfirmar
    modal.hidden = true
    alConfirmar = null
    accion?.()
  })
  modal.addEventListener('mousedown', (e) => { if (e.target === modal) cerrarModal() })

  // ---------- Foco atrapado en diálogos abiertos (modal y paneles laterales) ----------
  const enfocables = 'a[href], button:not([disabled]), input:not([disabled]):not([type=hidden]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'
  document.addEventListener('keydown', (e) => {
    const abierto = !modal.hidden ? modal : [...document.querySelectorAll('[data-dialogo]')].find((d) => !d.hidden)
    if (!abierto) return
    if (e.key === 'Escape' && abierto === modal) { cerrarModal(); return }
    if (e.key !== 'Tab') return
    const lista = [...abierto.querySelectorAll(enfocables)].filter((el) => el.offsetParent !== null)
    if (!lista.length) return
    const primero = lista[0]
    const ultimo = lista[lista.length - 1]
    if (e.shiftKey && document.activeElement === primero) { e.preventDefault(); ultimo.focus() }
    else if (!e.shiftKey && document.activeElement === ultimo) { e.preventDefault(); primero.focus() }
  })

  // ---------- Formularios: obligatorios, ayudas, validación y estado de envío ----------
  let contadorIds = 0
  const idPara = (el) => el.id || (el.id = `campo-${++contadorIds}`)
  const etiquetaDe = (campo) => campo.id ? document.querySelector(`label[for="${campo.id}"]`) : campo.closest('label')
  // Los radios se tratan como un grupo: un asterisco en el <legend>, un solo error y una sola marca de inválido.
  const grupoDe = (campo) => campo.type === 'radio' && campo.name && campo.form
    ? [...campo.form.querySelectorAll(`input[type="radio"][name="${CSS.escape(campo.name)}"]`)]
    : [campo]
  const leyendaDe = (campo) => campo.closest('fieldset')?.querySelector('legend') || etiquetaDe(campo)

  const marcarObligatorios = (raiz) => {
    raiz.querySelectorAll('input[required], select[required], textarea[required]').forEach((campo) => {
      if (campo.type === 'hidden') return
      const etiqueta = campo.type === 'radio' ? leyendaDe(campo) : etiquetaDe(campo)
      if (!etiqueta || etiqueta.querySelector('.requerido')) return
      const asterisco = document.createElement('span')
      asterisco.className = 'requerido'
      asterisco.setAttribute('aria-hidden', 'true')
      asterisco.textContent = ' *'
      const destino = etiqueta.querySelector('span:not(.requerido)') && campo.type === 'checkbox' ? etiqueta.querySelector('span') : etiqueta
      destino.append(asterisco)
    })
  }

  const agregarAyudas = (raiz) => {
    raiz.querySelectorAll('[data-ayuda]').forEach((campo) => {
      const etiqueta = etiquetaDe(campo)
      if (!etiqueta || etiqueta.querySelector('.tooltip-envoltura')) return
      const id = `${idPara(campo)}-ayuda`
      const envoltura = document.createElement('span')
      envoltura.className = 'tooltip-envoltura'
      envoltura.innerHTML = `<button type="button" class="tooltip-boton" aria-label="Ayuda: ${campo.dataset.ayuda.replaceAll('"', '&quot;')}" aria-describedby="${id}">
          <svg viewBox="0 0 20 20" width="18" height="18" fill="none" aria-hidden="true"><circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.5"/><path d="M7.8 7.6a2.3 2.3 0 1 1 3.3 2.1c-.7.3-1.1.9-1.1 1.6v.4M10 14.2v.2" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
        </button><span role="tooltip" id="${id}" class="tooltip-texto" hidden></span>`
      envoltura.querySelector('[role=tooltip]').textContent = campo.dataset.ayuda
      etiqueta.append(envoltura)
      const boton = envoltura.querySelector('button')
      const texto = envoltura.querySelector('[role=tooltip]')
      const mostrar = () => { texto.hidden = false }
      const ocultar = () => { texto.hidden = true }
      boton.addEventListener('mouseenter', mostrar)
      boton.addEventListener('mouseleave', ocultar)
      boton.addEventListener('focus', mostrar)
      boton.addEventListener('blur', ocultar)
      boton.addEventListener('click', (e) => { e.preventDefault(); texto.hidden = !texto.hidden })
      boton.addEventListener('keydown', (e) => { if (e.key === 'Escape') ocultar() })
    })
  }

  const mensajeDeError = (campo) => {
    const v = campo.validity
    if (v.customError) return campo.validationMessage || 'Revisá este campo.'
    if (v.valueMissing) {
      if (campo.type === 'checkbox') return 'Tenés que marcar esta casilla para continuar.'
      if (campo.type === 'radio') return 'Elegí una opción.'
      if (campo.type === 'file') return 'Tenés que seleccionar al menos un archivo.'
      if (campo.tagName === 'SELECT') return 'Elegí una opción.'
      return 'Este campo es obligatorio.'
    }
    if (v.typeMismatch && campo.type === 'email') return 'Ingresá un email válido.'
    if (v.typeMismatch) return 'El formato no es válido.'
    if (v.badInput) return campo.type === 'number' ? 'Ingresá un número.' : 'El valor no es válido.'
    if (v.rangeUnderflow) return `Ingresá un valor mayor o igual a ${campo.min}.`
    if (v.rangeOverflow) return `Ingresá un valor menor o igual a ${campo.max}.`
    if (v.tooShort) return `Debe tener al menos ${campo.minLength} caracteres.`
    if (v.tooLong) return `Puede tener como máximo ${campo.maxLength} caracteres.`
    if (v.stepMismatch) return 'Ingresá un número válido.'
    if (v.patternMismatch) return campo.dataset.errorFormato || 'El formato no es válido.'
    return 'Revisá este campo.'
  }

  const limpiarError = (campo) => {
    const grupo = grupoDe(campo)
    const idError = grupo[0].id ? `${grupo[0].id}-error` : null
    grupo.forEach((c) => {
      c.removeAttribute('aria-invalid')
      if (!idError) return
      const descr = (c.getAttribute('aria-describedby') || '').split(' ').filter((d) => d && d !== idError)
      descr.length ? c.setAttribute('aria-describedby', descr.join(' ')) : c.removeAttribute('aria-describedby')
    })
    if (idError) document.getElementById(idError)?.remove()
  }

  // mensaje: texto propio (por ejemplo, un error que devolvió el servidor); si no viene, se deduce de la validación.
  const mostrarError = (campo, mensaje = null) => {
    limpiarError(campo)
    const grupo = grupoDe(campo)
    const id = `${idPara(grupo[0])}-error`
    const error = document.createElement('p')
    error.id = id
    error.className = 'error-campo'
    error.innerHTML = ICONO_ERROR_CAMPO
    error.append(mensaje || mensajeDeError(campo))
    // El error va debajo del campo (o debajo de su contenedor si el campo está oculto, como los archivos;
    // en los radios, debajo del grupo de opciones; si el campo comparte fila con otro elemento, como la unidad
    // de medida, debajo de toda la fila marcada con data-contenedor-campo)
    const ancla = campo.closest('[data-contenedor-campo]')
      || (campo.type === 'radio' ? (campo.closest('.grupo-opciones') || campo.closest('label') || campo)
      : campo.classList.contains('sr-only') ? (etiquetaDe(campo) || campo)
      : (campo.closest('.relative') || campo.closest('label') || campo))
    ancla.after(error)
    grupo.forEach((c) => {
      c.setAttribute('aria-invalid', 'true')
      c.setAttribute('aria-describedby', [c.getAttribute('aria-describedby'), id].filter(Boolean).join(' '))
    })
  }

  const ponerEnCarga = (boton) => {
    if (!boton || boton.getAttribute('aria-busy') === 'true') return
    boton.dataset.textoOriginal = boton.innerHTML
    const texto = boton.dataset.cargando || boton.form?.dataset.cargando || 'Procesando…'
    boton.innerHTML = `<span class="spinner" aria-hidden="true"></span><span class="ml-2">${texto}</span>`
    boton.setAttribute('aria-busy', 'true')
    boton.disabled = true
  }
  window.ponerEnCarga = ponerEnCarga
  // Al volver con "Atrás", el navegador puede restaurar la página desde caché: restauramos los botones
  window.addEventListener('pageshow', () => {
    document.querySelectorAll('[aria-busy="true"][data-texto-original]').forEach((b) => {
      b.innerHTML = b.dataset.textoOriginal
      b.removeAttribute('aria-busy')
      b.disabled = false
    })
  })

  const prepararFormulario = (form) => {
    if (form.dataset.preparado) return
    form.dataset.preparado = 'true'
    form.noValidate = true // usamos nuestros mensajes en español en lugar de los del navegador

    const campos = () => [...form.querySelectorAll('input, select, textarea')].filter((c) => c.type !== 'hidden' && !c.disabled && c.willValidate)
    const tieneObligatorios = form.querySelector('[required]')
    if (tieneObligatorios && !form.querySelector('.nota-obligatorios') && !form.dataset.sinNota) {
      const nota = document.createElement('p')
      nota.className = 'nota-obligatorios mb-4'
      nota.innerHTML = 'Los campos marcados con <span class="requerido" aria-hidden="true">*</span> son obligatorios.'
      form.prepend(nota)
    }

    form.addEventListener('input', (e) => { if (e.target.getAttribute('aria-invalid') === 'true' && e.target.checkValidity()) limpiarError(e.target) })
    form.addEventListener('change', (e) => { if (e.target.getAttribute('aria-invalid') === 'true' && e.target.checkValidity()) limpiarError(e.target) })

    // Errores por campo que devolvió el servidor al rechazar el envío:
    //   <p hidden data-error-servidor data-campo="nombreDelCampo">Mensaje</p> dentro del formulario.
    // Se marcan igual que los del navegador y se quitan cuando la persona corrige ese campo.
    const conErrorServidor = []
    form.querySelectorAll('[data-error-servidor]').forEach((aviso) => {
      const campo = form.querySelector(`[name="${CSS.escape(aviso.dataset.campo)}"]:not([type=hidden])`)
      aviso.remove()
      if (!campo) return
      mostrarError(campo, aviso.textContent.trim())
      conErrorServidor.push(campo)
    })
    if (conErrorServidor.length && !form.hidden) {
      conErrorServidor[0].scrollIntoView({ block: 'center' })
      conErrorServidor[0].focus({ preventScroll: true })
    }

    form.addEventListener('submit', (e) => {
      // Un grupo de radios cuenta como un solo campo
      const gruposVistos = new Set()
      const invalidos = campos().filter((c) => !c.checkValidity())
        .filter((c) => c.type !== 'radio' || (!gruposVistos.has(c.name) && gruposVistos.add(c.name)))
      campos().forEach(limpiarError)
      if (invalidos.length) {
        e.preventDefault()
        invalidos.forEach((c) => mostrarError(c))
        invalidos[0].focus()
        mostrarToast(invalidos.length === 1 ? 'Revisá el campo marcado en rojo.' : `Revisá los ${invalidos.length} campos marcados en rojo.`, 'error')
        return
      }
      if (form.dataset.confirmar && !form.dataset.confirmado) {
        e.preventDefault()
        pedirConfirmacion({ titulo: form.dataset.confirmarTitulo, texto: form.dataset.confirmar, boton: form.dataset.confirmarBoton }, () => {
          form.dataset.confirmado = 'true'
          if (form.dataset.envioPropio) form.dispatchEvent(new Event('submit', { cancelable: true }))
          else { ponerEnCarga(e.submitter || form.querySelector('[type=submit]')); form.submit() }
        })
        return
      }
      if (form.dataset.envioPropio) return // el formulario maneja su propio envío (por ejemplo, la importación de CSV)
      ponerEnCarga(e.submitter || form.querySelector('[type=submit]'))
      document.getElementById('barra-carga')?.classList.add('activa')
    })
  }

  document.querySelectorAll('form').forEach((form) => {
    marcarObligatorios(form)
    agregarAyudas(form)
    prepararFormulario(form)
  })
  agregarAyudas(document)

  // ---------- Pistas de ayuda (onboarding), descartables y solo la primera vez ----------
  document.querySelectorAll('[data-pista]').forEach((pista) => {
    const clave = `donatrack-pista-${pista.dataset.pista}`
    if (leerPreferencia(clave) === 'vista') { pista.remove(); return }
    pista.hidden = false
    pista.querySelector('[data-pista-cerrar]')?.addEventListener('click', () => {
      guardarPreferencia(clave, 'vista')
      pista.remove()
    })
  })

  // ---------- Barra de carga al navegar entre pantallas ----------
  const barra = document.createElement('div')
  barra.id = 'barra-carga'
  barra.setAttribute('aria-hidden', 'true')
  document.body.append(barra)
  document.addEventListener('click', (e) => {
    const enlace = e.target.closest('a[href]')
    if (!enlace || e.defaultPrevented || e.ctrlKey || e.metaKey || e.shiftKey || enlace.target === '_blank') return
    if (enlace.dataset.cargando) ponerEnCarga(enlace) // por ejemplo, "Ingresar con Google"
    const url = new URL(enlace.href, location.href)
    if (url.origin !== location.origin || url.hash && url.pathname === location.pathname) return
    barra.classList.add('activa')
    enlace.setAttribute('aria-busy', 'true')
  })
  window.addEventListener('pageshow', () => barra.classList.remove('activa'))
})()

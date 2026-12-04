// Comportamiento de la barra superior: menús desplegables y navegación móvil.
document.addEventListener('DOMContentLoaded', () => {
  const header = document.getElementById('site-header')
  if (!header) return

  const mobileToggle = document.getElementById('mobile-toggle')
  const mobileNav = document.getElementById('mobile-navigation')

  const setOpen = (toggle, open) => {
    const panel = document.getElementById(toggle.getAttribute('aria-controls'))
    toggle.setAttribute('aria-expanded', String(open))
    if (panel) panel.hidden = !open
  }

  const closeAllMenus = (except) => {
    header.querySelectorAll('[data-menu-toggle]').forEach((toggle) => {
      if (toggle !== except) setOpen(toggle, false)
    })
  }

  const setMobileOpen = (open) => {
    if (!mobileToggle || !mobileNav) return
    mobileNav.hidden = !open
    mobileToggle.setAttribute('aria-expanded', String(open))
    mobileToggle.setAttribute('aria-label', open ? 'Cerrar menú' : 'Abrir menú')
    mobileToggle.querySelector('[data-icon-open]').toggleAttribute('hidden', open)
    mobileToggle.querySelector('[data-icon-close]').toggleAttribute('hidden', !open)
  }

  header.querySelectorAll('[data-menu-toggle]').forEach((toggle) => {
    toggle.addEventListener('click', () => {
      const open = toggle.getAttribute('aria-expanded') !== 'true'
      closeAllMenus(toggle)
      setOpen(toggle, open)
    })
  })

  mobileToggle?.addEventListener('click', () => {
    setMobileOpen(mobileNav.hidden)
  })

  document.addEventListener('mousedown', (event) => {
    if (!header.contains(event.target)) {
      closeAllMenus()
      setMobileOpen(false)
    }
  })

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') {
      closeAllMenus()
      setMobileOpen(false)
    }
  })
})

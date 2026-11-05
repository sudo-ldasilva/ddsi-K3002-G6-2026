// Interacciones de los formularios de acceso (iniciar sesión y registro).
document.addEventListener('DOMContentLoaded', () => {
  // Mostrar / ocultar contraseña
  document.querySelectorAll('[data-toggle-password]').forEach((button) => {
    const input = document.getElementById(button.dataset.togglePassword)
    const tachado = button.querySelector('[data-tachado]')
    button.addEventListener('click', () => {
      const visible = input.type === 'text'
      input.type = visible ? 'password' : 'text'
      tachado?.toggleAttribute('hidden', visible)
      button.setAttribute('aria-label', visible ? 'Mostrar contraseña' : 'Ocultar contraseña')
    })
  })

  // Registro: alternar campos de persona donante / entidad beneficiaria
  const opciones = document.querySelectorAll('input[name="tipoCuenta"]')
  const actualizarTipoCuenta = () => {
    const tipo = document.querySelector('input[name="tipoCuenta"]:checked')?.value
    document.querySelectorAll('[data-tipo-cuenta]').forEach((grupo) => {
      const activo = grupo.dataset.tipoCuenta === tipo
      grupo.hidden = !activo
      grupo.querySelectorAll('input, select').forEach((campo) => {
        campo.disabled = !activo
      })
    })
    const titulo = document.getElementById('titulo-datos')
    if (titulo) titulo.textContent = tipo === 'ENTIDAD' ? 'Datos de la entidad' : 'Datos personales'
  }
  opciones.forEach((opcion) => opcion.addEventListener('change', actualizarTipoCuenta))
  if (opciones.length) actualizarTipoCuenta()
})

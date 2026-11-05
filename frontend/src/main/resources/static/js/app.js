// Menú hamburguesa (mobile)
const toggle = document.getElementById('navToggle');
const navbar = document.getElementById('navbar');
if (toggle && navbar) {
    toggle.addEventListener('click', () => {
        const abierto = navbar.classList.toggle('open');
        toggle.setAttribute('aria-expanded', abierto);
    });
}

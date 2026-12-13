// Selector de mes y año en un popup (ranking de donantes).
// Muestra un año con sus 12 meses; las flechas cambian de año. Hacia atrás no hay límite;
// hacia adelante llega hasta el año del último mes cerrado, y los meses que todavía no cerraron
// (el mes en curso y los futuros) quedan deshabilitados. Al elegir un mes se envía el formulario
// con ?anio=&mes= (el servidor vuelve a validar).
(function () {
    'use strict';

    var ABREVIATURAS = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];
    var NOMBRES = ['Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
        'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'];

    function iniciar(raiz) {
        var form = raiz.closest('form');
        var boton = raiz.querySelector('[data-selector-mes-boton]');
        var panel = raiz.querySelector('[data-selector-mes-panel]');
        var textoAnio = raiz.querySelector('[data-selector-mes-anio]');
        var grilla = raiz.querySelector('[data-selector-mes-grilla]');
        var anterior = raiz.querySelector('[data-selector-mes-anterior]');
        var siguiente = raiz.querySelector('[data-selector-mes-siguiente]');
        if (!form || !boton || !panel || !textoAnio || !grilla || !anterior || !siguiente) return;

        var anioElegido = Number(raiz.dataset.anio);
        var mesElegido = Number(raiz.dataset.mes);
        var ultimoAnio = Number(raiz.dataset.ultimoAnio);
        var ultimoMes = Number(raiz.dataset.ultimoMes);
        var anioVisible = anioElegido;

        function estaCerrado(anio, mes) {
            return anio < ultimoAnio || (anio === ultimoAnio && mes <= ultimoMes);
        }

        function elegir(anio, mes) {
            form.elements.anio.value = anio;
            form.elements.mes.value = mes;
            form.submit();
        }

        function dibujar() {
            textoAnio.textContent = anioVisible;
            anterior.disabled = anioVisible <= 1;
            siguiente.disabled = anioVisible >= ultimoAnio;
            grilla.replaceChildren();
            ABREVIATURAS.forEach(function (abreviatura, i) {
                var mes = i + 1;
                var habilitado = estaCerrado(anioVisible, mes);
                var seleccionado = anioVisible === anioElegido && mes === mesElegido;
                var celda = document.createElement('button');
                celda.type = 'button';
                celda.textContent = abreviatura;
                celda.disabled = !habilitado;
                celda.setAttribute('aria-label', NOMBRES[i] + ' ' + anioVisible + (habilitado ? '' : ' (todavía no cerró)'));
                if (seleccionado) celda.setAttribute('aria-current', 'true');
                celda.className = 'h-11 text-sm font-bold outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-primario '
                    + (seleccionado ? 'bg-primario text-white'
                        : habilitado ? 'bg-white text-tinta-fuerte hover:bg-fondo'
                            : 'cursor-not-allowed bg-white text-tinta-tenue opacity-50');
                if (habilitado) {
                    celda.addEventListener('click', function () { elegir(anioVisible, mes); });
                }
                grilla.appendChild(celda);
            });
        }

        function abrir() {
            anioVisible = anioElegido;
            dibujar();
            panel.hidden = false;
            boton.setAttribute('aria-expanded', 'true');
            var foco = grilla.querySelector('[aria-current]:not(:disabled)') || grilla.querySelector('button:not(:disabled)') || anterior;
            foco.focus();
        }

        function cerrar(devolverFoco) {
            if (panel.hidden) return;
            panel.hidden = true;
            boton.setAttribute('aria-expanded', 'false');
            if (devolverFoco) boton.focus();
        }

        boton.addEventListener('click', function () {
            if (panel.hidden) abrir(); else cerrar(false);
        });
        anterior.addEventListener('click', function () {
            if (anioVisible > 1) { anioVisible--; dibujar(); }
        });
        siguiente.addEventListener('click', function () {
            if (anioVisible < ultimoAnio) { anioVisible++; dibujar(); }
        });
        document.addEventListener('click', function (e) {
            if (!raiz.contains(e.target)) cerrar(false);
        });
        raiz.addEventListener('keydown', function (e) {
            if (e.key === 'Escape') { e.preventDefault(); cerrar(true); }
        });
    }

    document.querySelectorAll('[data-selector-mes]').forEach(iniciar);
})();
(function () {
    var form = document.getElementById('form-homologar');
    if (!form) return;

    var cupo = Number(form.dataset.cupo) || 0;
    var casillas = Array.prototype.slice.call(form.querySelectorAll('.homologar-casilla'));
    var usadosEl = document.getElementById('usados');

    function creditos(casilla) { return Number(casilla.dataset.creditos) || 0; }

    // recalcula los créditos elegidos y bloquea las casillas que ya no caben en el cupo
    function actualizar() {
        var usados = 0;
        casillas.forEach(function (c) { if (c.checked) usados += creditos(c); });
        if (usadosEl) usadosEl.textContent = usados;
        casillas.forEach(function (c) {
            c.disabled = !c.checked && usados + creditos(c) > cupo;
        });
    }

    // marca las primeras (en el orden de la lista) mientras quepan en el cupo
    var primeras = document.getElementById('btn-primeras');
    if (primeras) {
        primeras.addEventListener('click', function () {
            var usados = 0;
            casillas.forEach(function (c) {
                c.disabled = false;
                c.checked = false;
                if (usados + creditos(c) <= cupo) {
                    c.checked = true;
                    usados += creditos(c);
                }
            });
            actualizar();
        });
    }

    var limpiar = document.getElementById('btn-limpiar');
    if (limpiar) {
        limpiar.addEventListener('click', function () {
            casillas.forEach(function (c) { c.checked = false; });
            actualizar();
        });
    }

    casillas.forEach(function (c) { c.addEventListener('change', actualizar); });
    actualizar();
})();
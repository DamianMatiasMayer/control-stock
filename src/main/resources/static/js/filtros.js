// Filtros automáticos: al cambiar un desplegable, una casilla o una fecha, se envía el formulario solo.
// El texto no: ese se busca con el botón, para no recargar la página con cada letra.
const formularioFiltros = document.querySelector('form.filtros');

if (formularioFiltros) {
    const campos = formularioFiltros.querySelectorAll('select, input[type="checkbox"], input[type="date"]');
    for (const campo of campos) {
        campo.addEventListener('change', function () {
            formularioFiltros.submit();
        });
    }
}
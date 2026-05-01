// SGA - Scripts comunes
document.addEventListener('DOMContentLoaded', function () {
    // Auto-cerrar alertas tras 5 segundos
    document.querySelectorAll('.alert-auto').forEach(function (el) {
        setTimeout(function () {
            el.classList.remove('show');
            el.remove();
        }, 5000);
    });
});

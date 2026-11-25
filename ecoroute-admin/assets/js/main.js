/* Shared modal helpers: <button data-open-modal="id"> and <* data-close-modal> */
(function () {
    function open(id) {
        var el = document.getElementById(id);
        if (!el) return;
        el.hidden = false;
        var focusable = el.querySelector('input:checked, input, textarea, button, a');
        if (focusable) focusable.focus();
    }

    function close(el) {
        if (el) el.hidden = true;
    }

    window.EcoModal = { open: open, close: function (id) { close(document.getElementById(id)); } };

    document.addEventListener('click', function (e) {
        var opener = e.target.closest('[data-open-modal]');
        if (opener) {
            open(opener.getAttribute('data-open-modal'));
            return;
        }
        var closer = e.target.closest('[data-close-modal]');
        if (closer) {
            close(closer.closest('.modal-backdrop'));
            return;
        }
        if (e.target.classList && e.target.classList.contains('modal-backdrop')) {
            close(e.target);
        }
    });

    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
            document.querySelectorAll('.modal-backdrop:not([hidden])').forEach(close);
        }
    });
})();

/* Resolution proof page */
(function () {
    var fileInput = document.getElementById('proofFile');
    var preview = document.getElementById('proofPreview');
    var hint = document.getElementById('dropzoneHint');
    var form = document.getElementById('proofForm');

    fileInput.addEventListener('change', function () {
        var file = fileInput.files[0];
        if (!file) {
            preview.hidden = true;
            hint.hidden = false;
            return;
        }
        preview.src = URL.createObjectURL(file);
        preview.hidden = false;
        hint.hidden = true;
    });

    document.getElementById('markResolved').addEventListener('click', function () {
        if (!fileInput.files.length) {
            EcoModal.open('modal-proof');
            return;
        }
        document.getElementById('confirmText').textContent = 'The report will be marked as resolved with your photo as proof.';
        EcoModal.open('modal-confirm');
    });

    document.getElementById('confirmStatus').addEventListener('click', function () {
        form.submit();
    });

    // Server-side check sent the admin back here without a photo
    if (window.PROOF_MISSING) EcoModal.open('modal-proof');
})();

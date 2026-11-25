/* Report page: status change flow + map */
(function () {
    var form = document.getElementById('statusForm');
    var statusInput = document.getElementById('statusInput');
    var notesInput = document.getElementById('notesInput');
    var current = statusInput.value;

    function askConfirm(value, label) {
        statusInput.value = value;
        document.getElementById('confirmText').textContent = 'The report status will change to "' + label + '".';
        EcoModal.open('modal-confirm');
    }

    // 1. Pick a status
    document.getElementById('saveStatus').addEventListener('click', function () {
        var picked = document.querySelector('input[name="new_status"]:checked');
        EcoModal.close('modal-status');
        if (!picked || picked.value === current) return;

        if (picked.value === 'resolved') {
            // Resolved needs a photo, so continue on the proof page
            window.location.href = 'resolution_proof.php?id=' + window.REPORT.id;
        } else if (picked.value === 'not_found') {
            EcoModal.open('modal-notfound');
        } else {
            var label = picked.closest('label').querySelector('span:last-child').textContent.trim();
            askConfirm(picked.value, label);
        }
    });

    // 2. "Not found" asks for notes first
    document.getElementById('saveNotFound').addEventListener('click', function () {
        notesInput.value = document.getElementById('notFoundNotes').value.trim();
        EcoModal.close('modal-notfound');
        askConfirm('not_found', 'Not found');
    });

    // 3. Confirm and send
    document.getElementById('confirmStatus').addEventListener('click', function () {
        form.submit();
    });

    // 4. Success popup after the redirect
    if (window.REPORT.justUpdated) {
        EcoModal.open('modal-updated');
        history.replaceState(null, '', 'report.php?id=' + window.REPORT.id);
    }

    // Map
    var mapEl = document.getElementById('reportMap');
    if (mapEl && window.L) {
        var lat = parseFloat(mapEl.dataset.lat);
        var lng = parseFloat(mapEl.dataset.lng);
        var map = L.map(mapEl, { scrollWheelZoom: false }).setView([lat, lng], 16);
        L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '&copy; OpenStreetMap contributors'
        }).addTo(map);
        L.marker([lat, lng]).addTo(map);
    }
})();

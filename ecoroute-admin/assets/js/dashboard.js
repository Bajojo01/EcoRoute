/* Location filter: "All barangays" and individual barangays are mutually exclusive */
(function () {
    var list = document.getElementById('locationList');
    var all = document.getElementById('allBarangays');
    if (!list || !all) return;

    var boxes = list.querySelectorAll('input[name="locations[]"]');

    all.addEventListener('change', function () {
        if (all.checked) boxes.forEach(function (b) { b.checked = false; });
        else all.checked = true; // keep one option active
    });

    boxes.forEach(function (b) {
        b.addEventListener('change', function () {
            var anyChecked = Array.prototype.some.call(boxes, function (x) { return x.checked; });
            all.checked = !anyChecked;
        });
    });
})();

<?php
declare(strict_types=1);

require_once __DIR__ . '/functions.php';

if (!isAdminLoggedIn()) {
    header('Location: login.php');
    exit;
}

$currentAdmin = getCurrentAdmin();
$reportId     = (int) ($_GET['id'] ?? $_POST['report_id'] ?? 0);
$report       = getReportById($reportId);

if ($report === null) {
    header('Location: index.php');
    exit;
}

// ---- Status change (POST, then redirect back) ----
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $newStatus  = (string) ($_POST['status'] ?? '');
    $errorText  = null;
    $proofPath  = null;

    if (!verifyCsrfToken($_POST['csrf'] ?? null)) {
        $errorText = 'Your session expired. Please try again.';
    } elseif ($newStatus === 'Resolved') {
        $upload = uploadResolutionProof($_FILES['resolution_proof'] ?? null, $reportId);
        if ($upload['success']) {
            $proofPath = $upload['path'];
        } else {
            $errorText = $upload['error'];
        }
    }

    if ($errorText === null) {
        $result = updateReportStatus($reportId, $newStatus, (int) $_SESSION['admin_id'], $proofPath);
        if ($result['success']) {
            header('Location: reportReview.php?id=' . $reportId . '&updated=1');
            exit;
        }
        $errorText = $result['error'];
    }

    $_SESSION['flashError'] = $errorText;
    header('Location: reportReview.php?id=' . $reportId);
    exit;
}

$flashError = $_SESSION['flashError'] ?? null;
unset($_SESSION['flashError']);

$justUpdated = isset($_GET['updated']);
$history     = getReportHistory($reportId);

// the Android app saves the photo link in the "img" column (full public URL)
$photoUrl    = getReportImageUrl($report['img'] ?? null);
// resolution_proof is filled in when an admin marks the report Resolved
$proofUrl    = getReportImageUrl($report['resolution_proof'] ?? null);
// the Android app saves notes in "report_notes"
$reportNotes = trim((string) ($report['report_notes'] ?? ''));
$hasMap      = isset($report['latitude'], $report['longitude']) && is_numeric($report['latitude']) && is_numeric($report['longitude']);
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Report #<?= $reportId ?> | EcoRoute</title>
    <link rel="icon" href="assets/logo.png">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="style.css">
    <link rel="stylesheet" href="admin.css">
    <?php if ($hasMap): ?>
        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
    <?php endif; ?>
</head>
<body>
<div class="app">
    <aside class="sidebar">
        <div>
            <a class="brand" href="index.php">
                <img class="brand-logo" src="assets/logo.png" alt="EcoRoute logo">
                <span class="brand-name">EcoRoute</span>
                <a class="nav-link" href="admins.php">Admins</a>
            </a>
            <nav class="nav" aria-label="Main">
                <a class="nav-link is-active" href="index.php">Dashboard</a>
                <a class="nav-link" href="adminLogs.php">Admin logs</a>
            </nav>
        </div>
        <div class="sidebar-user">
            <strong><?= escapeHtml(trim(($currentAdmin['first_name'] ?? '') . ' ' . ($currentAdmin['last_name'] ?? ''))) ?></strong>
            <span>@<?= escapeHtml($currentAdmin['username'] ?? '') ?></span>
            <a href="logout.php">Log out</a>
        </div>
    </aside>

    <main class="main">
        <header class="page-head page-head-back">
            <a class="back" href="index.php" aria-label="Back to dashboard">
                <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true"><path fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" d="m15 6-6 6 6 6"/></svg>
            </a>
            <h1>Report <span class="muted-id">(#<?= $reportId ?>)</span></h1>
        </header>

        <?php if ($flashError): ?>
            <div class="alert" role="alert"><?= escapeHtml($flashError) ?></div>
        <?php endif; ?>

        <div class="chips">
            <span class="chip"><?= escapeHtml(formatDateTime($report['date_time_submitted'])) ?></span>
            <span class="badge status-<?= escapeHtml(statusSlug($report['status'])) ?>"><?= escapeHtml($report['status']) ?></span>
        </div>

        <div class="report-grid">
            <div class="report-col">
                <section class="panel">
                    <h2 class="panel-title">Image</h2>
                    <?php if ($photoUrl !== ''): ?>
                        <img class="photo" src="<?= escapeHtml($photoUrl) ?>" alt="Photo submitted with the report">
                    <?php else: ?>
                        <div class="photo photo-empty">No photo submitted</div>
                    <?php endif; ?>
                </section>

                <section class="panel">
                    <h2 class="panel-title">Map</h2>
                    <?php if ($hasMap): ?>
                        <div id="reportMap" class="map"
                             data-lat="<?= escapeHtml((string) $report['latitude']) ?>"
                             data-lng="<?= escapeHtml((string) $report['longitude']) ?>"></div>
                    <?php else: ?>
                        <div class="photo photo-empty"><?= escapeHtml($report['location_address'] ?: 'No location provided') ?></div>
                    <?php endif; ?>
                </section>

                <?php if ($proofUrl !== ''): ?>
                    <section class="panel">
                        <h2 class="panel-title">Resolution proof</h2>
                        <img class="photo" src="<?= escapeHtml($proofUrl) ?>" alt="Photo showing the resolved area">
                    </section>
                <?php endif; ?>
            </div>

            <div class="report-col">
                <section class="panel">
                    <h2 class="panel-title">Details</h2>
                    <dl class="details">
                        <div><dt>Category</dt><dd><?= escapeHtml($report['category']) ?></dd></div>
                        <div><dt>Estimated volume</dt><dd><?= escapeHtml($report['estimated_volume']) ?></dd></div>
                        <div><dt>Location</dt><dd><?= escapeHtml($report['location_address']) ?></dd></div>
                        <div><dt>Reporter</dt><dd><?= escapeHtml($report['reporter'] ?? 'Unknown') ?></dd></div>
                        <?php if (!empty($report['reporter_email'])): ?>
                            <div><dt>Reporter email</dt><dd><?= escapeHtml($report['reporter_email']) ?></dd></div>
                        <?php endif; ?>
                        <div><dt>Submitted</dt><dd><?= escapeHtml(formatDateTime($report['date_time_submitted'])) ?></dd></div>
                    </dl>
                </section>

                <?php if ($reportNotes !== ''): ?>
                    <section class="panel">
                        <h2 class="panel-title">Report notes</h2>
                        <p><?= nl2br(escapeHtml($reportNotes)) ?></p>
                    </section>
                <?php endif; ?>

                <button type="button" class="btn btn-primary btn-block" data-open-modal="modal-status">Status change</button>

                <section class="panel">
                    <h2 class="panel-title">Status history</h2>
                    <?php if (!$history): ?>
                        <p class="muted">No status changes yet.</p>
                    <?php else: ?>
                        <ul class="history">
                            <?php foreach ($history as $entry): ?>
                                <li>
                                    <span class="badge status-<?= escapeHtml(statusSlug($entry['status_changed'])) ?>"><?= escapeHtml($entry['status_changed']) ?></span>
                                    <span class="history-meta">
                                        <?= escapeHtml($entry['admin_name']) ?><br>
                                        <?= escapeHtml(formatDateTime($entry['date_time'])) ?>
                                    </span>
                                </li>
                            <?php endforeach; ?>
                        </ul>
                    <?php endif; ?>
                </section>
            </div>
        </div>
    </main>
</div>

<!-- Sent when the admin confirms a status change -->
<form id="statusForm" method="post" action="reportReview.php?id=<?= $reportId ?>" enctype="multipart/form-data">
    <input type="hidden" name="csrf" value="<?= escapeHtml(generateCsrfToken()) ?>">
    <input type="hidden" name="report_id" value="<?= $reportId ?>">
    <input type="hidden" name="status" id="statusInput" value="<?= escapeHtml($report['status']) ?>">
</form>

<div id="pageData" hidden
     data-current-status="<?= escapeHtml($report['status']) ?>"
     data-updated="<?= $justUpdated ? '1' : '0' ?>"></div>

<!-- Change status -->
<div class="modal-backdrop" id="modal-status" hidden>
    <div class="modal" role="dialog" aria-modal="true" aria-labelledby="status-title">
        <h2 id="status-title" class="modal-title">Change status</h2>
        <div class="check-list">
            <?php foreach (REPORT_STATUSES as $statusName): ?>
                <label class="check-row">
                    <input type="radio" name="newStatus" value="<?= escapeHtml($statusName) ?>" <?= $report['status'] === $statusName ? 'checked' : '' ?>>
                    <span class="dot" style="--c: var(--status-<?= escapeHtml(statusSlug($statusName)) ?>)"></span>
                    <span><?= escapeHtml($statusName) ?></span>
                </label>
            <?php endforeach; ?>
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-primary btn-block" id="saveStatus">Save</button>
            <button type="button" class="btn btn-ghost btn-block" data-close-modal>Cancel</button>
        </div>
    </div>
</div>

<!-- Resolution proof -->
<div class="modal-backdrop" id="modal-resolution" hidden>
    <div class="modal" role="dialog" aria-modal="true" aria-labelledby="resolution-title">
        <h2 id="resolution-title" class="modal-title">Resolution proof</h2>
        <label class="dropzone" for="proofFile">
            <img id="proofPreview" class="photo" alt="Preview of the selected photo" hidden>
            <span class="dropzone-hint" id="dropzoneHint">
                <strong>Choose a photo</strong>
                <span>JPG, PNG or WebP, up to 5 MB</span>
            </span>
        </label>
        <input type="file" id="proofFile" name="resolution_proof" form="statusForm" accept="image/jpeg,image/png,image/webp" class="sr-only">
        <div class="modal-actions">
            <button type="button" class="btn btn-primary btn-block" id="markResolved">Mark as resolved</button>
            <button type="button" class="btn btn-ghost btn-block" data-close-modal>Cancel</button>
        </div>
    </div>
</div>

<!-- Resolution proof required -->
<div class="modal-backdrop" id="modal-proof-required" hidden>
    <div class="modal modal-center" role="alertdialog" aria-modal="true" aria-labelledby="proof-required-title">
        <span class="modal-icon" aria-hidden="true">!</span>
        <h2 id="proof-required-title" class="modal-title">Resolution proof required</h2>
        <p class="modal-text">Add a photo of the cleaned-up area before marking this report as resolved.</p>
        <div class="modal-actions">
            <button type="button" class="btn btn-primary btn-block" id="proofRequiredBack">Back</button>
        </div>
    </div>
</div>

<!-- Confirm -->
<div class="modal-backdrop" id="modal-confirm" hidden>
    <div class="modal modal-center" role="alertdialog" aria-modal="true" aria-labelledby="confirm-title">
        <span class="modal-icon" aria-hidden="true">!</span>
        <h2 id="confirm-title" class="modal-title">Change status?</h2>
        <p class="modal-text" id="confirmText"></p>
        <div class="modal-actions">
            <button type="button" class="btn btn-primary btn-block" id="confirmStatus">Confirm</button>
            <button type="button" class="btn btn-ghost btn-block" data-close-modal>Cancel</button>
        </div>
    </div>
</div>

<!-- Status updated -->
<div class="modal-backdrop" id="modal-updated" hidden>
    <div class="modal modal-center" role="alertdialog" aria-modal="true" aria-labelledby="updated-title">
        <span class="modal-icon modal-icon-ok" aria-hidden="true">&#10003;</span>
        <h2 id="updated-title" class="modal-title">Status updated</h2>
        <div class="modal-actions">
            <button type="button" class="btn btn-primary btn-block" data-close-modal>Back to report</button>
            <a class="btn btn-ghost btn-block" href="index.php">Dashboard</a>
        </div>
    </div>
</div>

<?php if ($hasMap): ?>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<?php endif; ?>
<script>
(function () {
    // ---- Modal helpers ----
    function openModal(id) {
        var el = document.getElementById(id);
        if (!el) return;
        el.hidden = false;
        var focusable = el.querySelector('input:checked, input, textarea, button, a');
        if (focusable) focusable.focus();
    }
    function closeModal(el) { if (el) el.hidden = true; }

    document.addEventListener('click', function (e) {
        var opener = e.target.closest('[data-open-modal]');
        if (opener) { openModal(opener.getAttribute('data-open-modal')); return; }

        var closer = e.target.closest('[data-close-modal]');
        if (closer) { closeModal(closer.closest('.modal-backdrop')); return; }

        if (e.target.classList && e.target.classList.contains('modal-backdrop')) closeModal(e.target);
    });
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
            document.querySelectorAll('.modal-backdrop:not([hidden])').forEach(closeModal);
        }
    });

    // ---- Status change flow ----
    var pageData = document.getElementById('pageData');
    var currentStatus = pageData.dataset.currentStatus;
    var statusForm = document.getElementById('statusForm');
    var statusInput = document.getElementById('statusInput');
    var proofFile = document.getElementById('proofFile');

    function askConfirm(statusName) {
        statusInput.value = statusName;
        document.getElementById('confirmText').textContent = 'The report status will change to "' + statusName + '".';
        openModal('modal-confirm');
    }

    document.getElementById('saveStatus').addEventListener('click', function () {
        var picked = document.querySelector('input[name="newStatus"]:checked');
        closeModal(document.getElementById('modal-status'));
        if (!picked || picked.value === currentStatus) return;

        if (picked.value === 'Resolved') {
            statusInput.value = 'Resolved';
            openModal('modal-resolution');
        } else {
            askConfirm(picked.value);
        }
    });

    // Resolution proof photo preview
    var preview = document.getElementById('proofPreview');
    var hint = document.getElementById('dropzoneHint');
    proofFile.addEventListener('change', function () {
        var file = proofFile.files[0];
        if (!file) { preview.hidden = true; hint.hidden = false; return; }
        preview.src = URL.createObjectURL(file);
        preview.hidden = false;
        hint.hidden = true;
    });

    document.getElementById('markResolved').addEventListener('click', function () {
        closeModal(document.getElementById('modal-resolution'));
        if (!proofFile.files.length) {
            openModal('modal-proof-required');
            return;
        }
        askConfirm('Resolved');
    });

    document.getElementById('proofRequiredBack').addEventListener('click', function () {
        closeModal(document.getElementById('modal-proof-required'));
        openModal('modal-resolution');
    });

    document.getElementById('confirmStatus').addEventListener('click', function () {
        statusForm.submit();
    });

    // ---- Success popup after redirect ----
    if (pageData.dataset.updated === '1') {
        openModal('modal-updated');
        history.replaceState(null, '', 'reportReview.php?id=<?= $reportId ?>');
    }

    // ---- Map ----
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
</script>
</body>
</html>
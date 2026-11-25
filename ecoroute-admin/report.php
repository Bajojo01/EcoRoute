<?php
require __DIR__ . '/includes/auth.php';
require_login();

$report = find_report((int) ($_GET['id'] ?? 0));
if (!$report) {
    redirect('dashboard.php');
}

$justUpdated  = isset($_GET['updated']);
$pageTitle    = 'Report ' . report_code($report['id']);
$useLeaflet   = !empty($report['latitude']);
$extraScripts = ['assets/js/report.js'];
include __DIR__ . '/includes/header.php';
?>
<header class="page-head page-head-back">
    <a class="back" href="dashboard.php" aria-label="Back to dashboard">
        <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true"><path fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" d="m15 6-6 6 6 6"/></svg>
    </a>
    <h1>Report <span class="muted-id">(<?= h(report_code($report['id'])) ?>)</span></h1>
</header>

<div class="chips">
    <span class="chip"><?= h(format_dt($report['submitted_at'])) ?></span>
    <?= status_badge($report['status']) ?>
</div>

<div class="report-grid">
    <div class="report-col">
        <section class="panel">
            <h2 class="panel-title">Image</h2>
            <?php if ($report['photo']): ?>
                <img class="photo" src="<?= h($report['photo']) ?>" alt="Photo submitted with the report">
            <?php else: ?>
                <div class="photo photo-empty">No photo submitted</div>
            <?php endif; ?>
        </section>

        <section class="panel">
            <h2 class="panel-title">Map</h2>
            <?php if ($report['latitude']): ?>
                <div id="reportMap" class="map" data-lat="<?= h($report['latitude']) ?>" data-lng="<?= h($report['longitude']) ?>"></div>
            <?php else: ?>
                <div class="photo photo-empty">No coordinates provided</div>
            <?php endif; ?>
        </section>

        <?php if ($report['proof_photo']): ?>
            <section class="panel">
                <h2 class="panel-title">Resolution proof</h2>
                <img class="photo" src="<?= h(UPLOAD_URL . $report['proof_photo']) ?>" alt="Photo showing the resolved area">
            </section>
        <?php endif; ?>
    </div>

    <div class="report-col">
        <section class="panel">
            <h2 class="panel-title">Details</h2>
            <dl class="details">
                <div><dt>Category</dt><dd><?= h($report['category']) ?></dd></div>
                <div><dt>Estimated volume</dt><dd><?= h($report['est_volume']) ?></dd></div>
                <div><dt>Location</dt><dd><?= h($report['barangay']) ?>, <?= h($report['location']) ?></dd></div>
                <div><dt>Submitted</dt><dd><?= h(format_dt($report['submitted_at'])) ?></dd></div>
                <?php if ($report['updated_at']): ?>
                    <div><dt>Last updated</dt><dd><?= h(format_dt($report['updated_at'])) ?></dd></div>
                <?php endif; ?>
            </dl>
        </section>

        <section class="panel">
            <h2 class="panel-title">Report notes</h2>
            <?php if (trim((string) $report['notes']) !== ''): ?>
                <p class="notes"><?= nl2br(h($report['notes'])) ?></p>
            <?php else: ?>
                <p class="muted">No notes yet.</p>
            <?php endif; ?>
        </section>

        <button type="button" class="btn btn-primary btn-block" data-open-modal="modal-status">Status change</button>
    </div>
</div>

<!-- Submitted after the admin confirms a new status -->
<form id="statusForm" method="post" action="actions/update_status.php">
    <input type="hidden" name="csrf" value="<?= h(csrf_token()) ?>">
    <input type="hidden" name="id" value="<?= (int) $report['id'] ?>">
    <input type="hidden" name="status" id="statusInput" value="<?= h($report['status']) ?>">
    <input type="hidden" name="notes" id="notesInput" value="">
</form>

<?php
include __DIR__ . '/includes/modals/status_change.php';
include __DIR__ . '/includes/modals/not_found.php';
include __DIR__ . '/includes/modals/confirm_status.php';
include __DIR__ . '/includes/modals/status_updated.php';
?>
<script>
    window.REPORT = { id: <?= (int) $report['id'] ?>, justUpdated: <?= $justUpdated ? 'true' : 'false' ?> };
</script>
<?php include __DIR__ . '/includes/footer.php'; ?>

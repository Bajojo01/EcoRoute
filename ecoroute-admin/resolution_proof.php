<?php
require __DIR__ . '/includes/auth.php';
require_login();

$report = find_report((int) ($_GET['id'] ?? 0));
if (!$report) {
    redirect('dashboard.php');
}

$missingProof = ($_GET['error'] ?? '') === 'proof';
$badFile      = ($_GET['error'] ?? '') === 'file';

$pageTitle    = 'Resolution proof';
$extraScripts = ['assets/js/proof.js'];
include __DIR__ . '/includes/header.php';
?>
<header class="page-head page-head-back">
    <a class="back" href="report.php?id=<?= (int) $report['id'] ?>" aria-label="Back to report">
        <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true"><path fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" d="m15 6-6 6 6 6"/></svg>
    </a>
    <h1>Resolution proof</h1>
</header>

<?php if ($badFile): ?>
    <div class="alert" role="alert">That file couldn't be used. Upload a JPG, PNG or WebP image under 5 MB.</div>
<?php endif; ?>

<form id="proofForm" class="proof-form" method="post" action="actions/update_status.php" enctype="multipart/form-data">
    <input type="hidden" name="csrf" value="<?= h(csrf_token()) ?>">
    <input type="hidden" name="id" value="<?= (int) $report['id'] ?>">
    <input type="hidden" name="status" value="resolved">

    <p class="muted">Report <?= h(report_code($report['id'])) ?> &middot; <?= h($report['barangay']) ?>, <?= h($report['location']) ?></p>

    <section class="panel">
        <h2 class="panel-title">Photo</h2>
        <label class="dropzone" id="dropzone" for="proofFile">
            <img id="proofPreview" class="photo" alt="Preview of the selected photo" hidden>
            <span class="dropzone-hint" id="dropzoneHint">
                <strong>Choose a photo</strong>
                <span>JPG, PNG or WebP, up to 5 MB</span>
            </span>
        </label>
        <input type="file" id="proofFile" name="proof" accept="image/jpeg,image/png,image/webp" class="sr-only">
    </section>

    <label class="field">
        <span class="field-label">Report notes (optional)</span>
        <textarea name="notes" rows="3" placeholder="What was done to resolve this?"><?= h($report['notes']) ?></textarea>
    </label>

    <button type="button" class="btn btn-primary btn-block" id="markResolved">Mark as resolved</button>
</form>

<?php
include __DIR__ . '/includes/modals/confirm_status.php';
include __DIR__ . '/includes/modals/proof_required.php';
?>
<script>
    window.PROOF_MISSING = <?= $missingProof ? 'true' : 'false' ?>;
</script>
<?php include __DIR__ . '/includes/footer.php'; ?>

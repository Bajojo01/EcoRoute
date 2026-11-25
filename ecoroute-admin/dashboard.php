<?php
require __DIR__ . '/includes/auth.php';
require_login();

$barangays = all_barangays();
$selected  = clean_barangay_filter($_GET['locations'] ?? []);
$counts    = status_counts($selected);
$total     = array_sum($counts);
$reports   = list_reports($selected);

// Build the pie chart as a CSS conic-gradient
$stops = [];
$angle = 0;
foreach (STATUSES as $key => $s) {
    if ($counts[$key] === 0) {
        continue;
    }
    $slice  = $counts[$key] / $total * 360;
    $stops[] = "{$s['color']} {$angle}deg " . ($angle + $slice) . 'deg';
    $angle += $slice;
}
$pieStyle = $stops ? 'background: conic-gradient(' . implode(', ', $stops) . ')' : 'background: var(--line)';

$pageTitle    = 'Dashboard';
$extraScripts = ['assets/js/dashboard.js'];
include __DIR__ . '/includes/header.php';
?>
<header class="page-head">
    <h1>Dashboard</h1>
</header>

<div class="toolbar">
    <span class="toolbar-label">Location</span>
    <button type="button" class="select-btn" data-open-modal="modal-location" aria-haspopup="dialog">
        <span><?= h(filter_label($selected)) ?></span>
        <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" d="m6 9 6 6 6-6"/></svg>
    </button>
</div>

<section class="panel overview" aria-label="Reports overview">
    <div class="pie" style="<?= h($pieStyle) ?>" role="img" aria-label="Pie chart of report statuses"></div>

    <ul class="legend">
        <?php foreach (STATUSES as $key => $s): ?>
            <li>
                <span class="dot" style="--c:<?= h($s['color']) ?>"></span>
                <span class="legend-label"><?= h($s['label']) ?></span>
                <strong class="legend-count"><?= $counts[$key] ?></strong>
            </li>
        <?php endforeach; ?>
    </ul>

    <div class="total">
        <span class="total-label">Total of reports</span>
        <span class="total-number"><?= $total ?></span>
    </div>
</section>

<section aria-label="Reports">
    <h2 class="section-title">Reports</h2>

    <?php if (!$reports): ?>
        <div class="panel empty">
            <p>No reports in <?= h(strtolower(filter_label($selected))) ?> yet.</p>
            <a class="btn btn-ghost" href="dashboard.php">Show all barangays</a>
        </div>
    <?php else: ?>
        <div class="report-list">
            <?php foreach ($reports as $r): ?>
                <a class="report-row" href="report.php?id=<?= (int) $r['id'] ?>">
                    <div class="report-main">
                        <strong class="report-loc"><?= h($r['barangay']) ?>, <?= h($r['location']) ?></strong>
                        <span class="report-meta"><?= h($r['category']) ?></span>
                        <span class="report-meta"><?= h(format_dt($r['submitted_at'])) ?></span>
                    </div>
                    <?= status_badge($r['status']) ?>
                </a>
            <?php endforeach; ?>
        </div>
    <?php endif; ?>
</section>

<?php include __DIR__ . '/includes/modals/location_filter.php'; ?>
<?php include __DIR__ . '/includes/footer.php'; ?>

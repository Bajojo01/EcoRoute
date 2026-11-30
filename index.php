<?php
declare(strict_types=1);

require_once __DIR__ . '/functions.php';

if (!isAdminLoggedIn()) {
    header('Location: login.php');
    exit;
}

$currentAdmin = getCurrentAdmin();

// ---- Filters and paging ----
$filterStatus = trim((string) ($_GET['status'] ?? ''));
$searchText   = trim((string) ($_GET['search'] ?? ''));
$perPage      = 10;
$filters      = ['status' => $filterStatus, 'search' => $searchText];

$totalFiltered = countReports($filters);
$totalPages    = max(1, (int) ceil($totalFiltered / $perPage));
$pageNumber    = min(max(1, (int) ($_GET['page'] ?? 1)), $totalPages);
$reports       = getReports($filters, $perPage, ($pageNumber - 1) * $perPage);

function buildPageUrl(array $filters, int $pageNumber): string
{
    $query = array_filter($filters, fn($value) => $value !== '');
    if ($pageNumber > 1) $query['page'] = $pageNumber;
    return 'index.php' . ($query ? '?' . http_build_query($query) : '');
}

// ---- Dashboard data ----
$dashboard    = getDashboardData(30);
$totalReports = $dashboard['totalReports'];

// Pie chart (CSS conic-gradient)
$pieStops = [];
$angle    = 0.0;
foreach (REPORT_STATUSES as $statusName) {
    $count = $dashboard['statusCounts'][$statusName] ?? 0;
    if ($count === 0 || $totalReports === 0) continue;
    $slice      = $count / $totalReports * 360;
    $pieStops[] = sprintf('var(--status-%s) %.2Fdeg %.2Fdeg', statusSlug($statusName), $angle, $angle + $slice);
    $angle     += $slice;
}
$pieStyle = $pieStops ? 'background: conic-gradient(' . implode(', ', $pieStops) . ');' : 'background: var(--line);';

// Line chart: fill missing days with 0
$dayTotals = [];
foreach ($dashboard['reportsPerDay'] as $row) {
    $dayTotals[$row['day']] = (int) $row['total'];
}
$timezone  = new DateTimeZone(DISPLAY_TIMEZONE);
$chartDays = [];
for ($i = 29; $i >= 0; $i--) {
    $date        = (new DateTime('today', $timezone))->modify("-$i days");
    $chartDays[] = ['label' => $date->format('M d'), 'total' => $dayTotals[$date->format('Y-m-d')] ?? 0];
}
$maxDayTotal = max(1, max(array_column($chartDays, 'total')));
$chartWidth  = 640;
$chartHeight = 180;
$padX        = 8;
$padTop      = 12;
$padBottom   = 8;
$baseY       = $chartHeight - $padBottom;
$stepX       = ($chartWidth - 2 * $padX) / (count($chartDays) - 1);
$chartPoints = [];
foreach ($chartDays as $index => $day) {
    $chartPoints[] = [
        round($padX + $index * $stepX, 1),
        round($padTop + ($baseY - $padTop) * (1 - $day['total'] / $maxDayTotal), 1),
    ];
}
$linePoints = implode(' ', array_map(fn($p) => $p[0] . ',' . $p[1], $chartPoints));
$areaPoints = $linePoints . ' ' . end($chartPoints)[0] . ',' . $baseY . ' ' . $chartPoints[0][0] . ',' . $baseY;

$maxCategory = max(1, ...array_map(fn($row) => (int) $row['total'], $dashboard['byCategory'] ?: [['total' => 1]]));
$maxVolume   = max(1, ...array_map(fn($row) => (int) $row['total'], $dashboard['byVolume'] ?: [['total' => 1]]));
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dashboard | EcoRoute</title>
    <link rel="icon" href="assets/logo.png">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="style.css">
    <link rel="stylesheet" href="admin.css">
</head>

<body>
<div class="app">
    <aside class="sidebar">
        <div>
            <a class="brand" href="index.php">
                <img class="brand-logo" src="assets/logo.png" alt="EcoRoute">
                <span class="brand-name">EcoRoute</span>
            </a>
            <nav class="nav" aria-label="Main">
                <a class="nav-link is-active" href="index.php">Dashboard</a>
                <a class="nav-link" href="adminLogs.php">Admin logs</a>
                <a class="nav-link" href="admins.php">Admins</a>
            </nav>
        </div>
        <div class="sidebar-user">
            <strong><?= escapeHtml(trim(($currentAdmin['first_name'] ?? '') . ' ' . ($currentAdmin['last_name'] ?? ''))) ?></strong>
            <span>@<?= escapeHtml($currentAdmin['username'] ?? '') ?></span>
            <a href="logout.php">Log out</a>
        </div>
    </aside>

    <main class="main">
        <header class="page-head">
            <h1>Dashboard</h1>
        </header>

        <section class="panel overview" aria-label="Reports by status">
            <div class="pie" style="<?= escapeHtml($pieStyle) ?>" role="img" aria-label="Pie chart of report statuses"></div>

            <ul class="legend">
                <?php foreach (REPORT_STATUSES as $statusName): ?>
                    <li>
                        <span class="dot" style="--c: var(--status-<?= escapeHtml(statusSlug($statusName)) ?>)"></span>
                        <span class="legend-label"><?= escapeHtml($statusName) ?></span>
                        <strong class="legend-count"><?= (int) ($dashboard['statusCounts'][$statusName] ?? 0) ?></strong>
                    </li>
                <?php endforeach; ?>
            </ul>

            <div class="total">
                <span class="total-label">Total of reports</span>
                <span class="total-number"><?= $totalReports ?></span>
            </div>
        </section>

        <div class="chart-grid">
            <section class="panel chart-wide" aria-label="Reports per day">
                <h2 class="panel-title">Reports submitted, last 30 days</h2>
                <svg class="line-chart" viewBox="0 0 <?= $chartWidth ?> <?= $chartHeight ?>" role="img"
                     aria-label="Line chart of reports submitted per day over the last 30 days">
                    <line class="baseline" x1="<?= $padX ?>" y1="<?= $baseY ?>" x2="<?= $chartWidth - $padX ?>" y2="<?= $baseY ?>"/>
                    <polygon class="area" points="<?= escapeHtml($areaPoints) ?>"/>
                    <polyline class="line" points="<?= escapeHtml($linePoints) ?>"/>
                    <?php foreach ($chartPoints as $index => $point): ?>
                        <?php if ($chartDays[$index]['total'] > 0): ?>
                            <circle class="point" cx="<?= $point[0] ?>" cy="<?= $point[1] ?>" r="4">
                                <title><?= escapeHtml($chartDays[$index]['label']) ?>: <?= (int) $chartDays[$index]['total'] ?></title>
                            </circle>
                        <?php endif; ?>
                    <?php endforeach; ?>
                </svg>
                <div class="chart-axis">
                    <span><?= escapeHtml($chartDays[0]['label']) ?></span>
                    <span>Peak: <?= $maxDayTotal ?> per day</span>
                    <span><?= escapeHtml($chartDays[count($chartDays) - 1]['label']) ?></span>
                </div>
            </section>

            <section class="panel" aria-label="Reports by category">
                <h2 class="panel-title">Reports by category</h2>
                <?php if (!$dashboard['byCategory']): ?>
                    <p class="muted">No reports yet.</p>
                <?php else: ?>
                    <ul class="bar-list">
                        <?php foreach ($dashboard['byCategory'] as $row): ?>
                            <li class="bar-row">
                                <span class="bar-label"><?= escapeHtml($row['category']) ?></span>
                                <span class="bar-track"><span class="bar-fill" style="width: <?= round($row['total'] / $maxCategory * 100) ?>%"></span></span>
                                <span class="bar-value"><?= (int) $row['total'] ?></span>
                            </li>
                        <?php endforeach; ?>
                    </ul>
                <?php endif; ?>
            </section>

            <section class="panel" aria-label="Reports by estimated volume">
                <h2 class="panel-title">Reports by estimated volume</h2>
                <?php if (!$dashboard['byVolume']): ?>
                    <p class="muted">No reports yet.</p>
                <?php else: ?>
                    <ul class="bar-list">
                        <?php foreach ($dashboard['byVolume'] as $row): ?>
                            <li class="bar-row">
                                <span class="bar-label"><?= escapeHtml($row['estimated_volume']) ?></span>
                                <span class="bar-track"><span class="bar-fill" style="width: <?= round($row['total'] / $maxVolume * 100) ?>%"></span></span>
                                <span class="bar-value"><?= (int) $row['total'] ?></span>
                            </li>
                        <?php endforeach; ?>
                    </ul>
                <?php endif; ?>
            </section>
        </div>

        <h2 class="section-title">Reports</h2>

        <nav class="status-tabs" aria-label="Filter by status">
            <a class="status-tab <?= $filterStatus === '' ? 'is-active' : '' ?>"
            href="<?= escapeHtml(buildPageUrl(['status' => '', 'search' => $searchText], 1)) ?>">
                All <span class="status-tab-count"><?= $totalReports ?></span>
            </a>
            <?php foreach (REPORT_STATUSES as $statusName): ?>
                <a class="status-tab status-<?= escapeHtml(statusSlug($statusName)) ?> <?= $filterStatus === $statusName ? 'is-active' : '' ?>"
                href="<?= escapeHtml(buildPageUrl(['status' => $statusName, 'search' => $searchText], 1)) ?>">
                    <span class="dot"></span>
                    <?= escapeHtml($statusName) ?>
                    <span class="status-tab-count"><?= (int) ($dashboard['statusCounts'][$statusName] ?? 0) ?></span>
                </a>
            <?php endforeach; ?>
        </nav>

        <form class="filters" method="get" action="index.php">
            <input type="hidden" name="status" value="<?= escapeHtml($filterStatus) ?>">
            <label class="field field-search">
                <span class="field-label">Search</span>
                <input type="search" name="search" value="<?= escapeHtml($searchText) ?>" placeholder="Report ID, category, address or reporter">
            </label>
            <button type="submit" class="btn btn-primary">Search</button>
            <?php if ($filterStatus !== '' || $searchText !== ''): ?>
                <a class="btn btn-ghost" href="index.php">Reset</a>
            <?php endif; ?>
        </form>

        <div class="table-wrap">
            <?php if (!$reports): ?>
                <p class="empty">No reports match these filters.</p>
            <?php else: ?>
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Report</th>
                            <th>Category</th>
                            <th>Volume</th>
                            <th>Location</th>
                            <th>Reporter</th>
                            <th>Submitted</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php foreach ($reports as $report): ?>
                            <tr class="row-clickable" data-href="reportReview.php?id=<?= (int) $report['report_id'] ?>">
                                <td><a class="row-link" href="reportReview.php?id=<?= (int) $report['report_id'] ?>">#<?= (int) $report['report_id'] ?></a></td>
                                <td><?= escapeHtml($report['category']) ?></td>
                                <td><?= escapeHtml($report['estimated_volume']) ?></td>
                                <td><?= escapeHtml($report['location_address']) ?></td>
                                <td><?= escapeHtml($report['reporter'] ?? 'Unknown') ?></td>
                                <td class="cell-nowrap"><?= escapeHtml(formatDateTime($report['date_time_submitted'])) ?></td>
                                <td><span class="badge status-<?= escapeHtml(statusSlug($report['status'])) ?>"><?= escapeHtml($report['status']) ?></span></td>
                            </tr>
                        <?php endforeach; ?>
                    </tbody>
                </table>
            <?php endif; ?>
        </div>

        <?php if ($totalFiltered > 0): ?>
            <nav class="pagination" aria-label="Pagination">
                <span class="pagination-info">
                    Page <?= $pageNumber ?> of <?= $totalPages ?> &middot; <?= $totalFiltered ?> report<?= $totalFiltered === 1 ? '' : 's' ?>
                </span>
                <div class="pagination-links">
                    <?php if ($pageNumber > 1): ?>
                        <a class="btn btn-ghost btn-small" href="<?= escapeHtml(buildPageUrl($filters, $pageNumber - 1)) ?>">Previous</a>
                    <?php endif; ?>
                    <?php if ($pageNumber < $totalPages): ?>
                        <a class="btn btn-ghost btn-small" href="<?= escapeHtml(buildPageUrl($filters, $pageNumber + 1)) ?>">Next</a>
                    <?php endif; ?>
                </div>
            </nav>
        <?php endif; ?>
    </main>
</div>

<script>
document.querySelectorAll('tr[data-href]').forEach(function (row) {
    row.addEventListener('click', function (e) {
        if (e.target.closest('a')) return; // the #ID link still works normally
        window.location.href = row.dataset.href;
    });
});
</script>

</body>
</html>
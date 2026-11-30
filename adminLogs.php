<?php
declare(strict_types=1);

require_once __DIR__ . '/functions.php';

if (!isAdminLoggedIn()) {
    header('Location: login.php');
    exit;
}

$currentAdmin = getCurrentAdmin();

$perPage    = 50;
$totalLogs  = countAuditLogs();
$totalPages = max(1, (int) ceil($totalLogs / $perPage));
$pageNumber = min(max(1, (int) ($_GET['page'] ?? 1)), $totalPages);
$logs       = getAuditLogs($perPage, ($pageNumber - 1) * $perPage);
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin logs | EcoRoute</title>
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
                <img class="brand-logo" src="assets/logo.png" alt="EcoRoute logo">
                <span class="brand-name">EcoRoute</span>
                <a class="nav-link" href="admins.php">Admins</a>
            </a>
            <nav class="nav" aria-label="Main">
                <a class="nav-link" href="index.php">Dashboard</a>
                <a class="nav-link is-active" href="adminLogs.php">Admin logs</a>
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
            <h1>Admin logs</h1>
            <p class="muted">Every report status change, newest first.</p>
        </header>

        <div class="table-wrap">
            <?php if (!$logs): ?>
                <p class="empty">No status changes have been recorded yet.</p>
            <?php else: ?>
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Date and time</th>
                            <th>Report</th>
                            <th>Changed to</th>
                            <th>Changed by</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php foreach ($logs as $log): ?>
                            <tr>
                                <td class="cell-nowrap"><?= escapeHtml(formatDateTime($log['date_time'])) ?></td>
                                <td><a class="row-link" href="reportReview.php?id=<?= (int) $log['report_id'] ?>">#<?= (int) $log['report_id'] ?></a></td>
                                <td><span class="badge status-<?= escapeHtml(statusSlug($log['status_changed'])) ?>"><?= escapeHtml($log['status_changed']) ?></span></td>
                                <td><?= escapeHtml($log['admin_name']) ?></td>
                            </tr>
                        <?php endforeach; ?>
                    </tbody>
                </table>
            <?php endif; ?>
        </div>

        <?php if ($totalLogs > 0): ?>
            <nav class="pagination" aria-label="Pagination">
                <span class="pagination-info">
                    Page <?= $pageNumber ?> of <?= $totalPages ?> &middot; <?= $totalLogs ?> entr<?= $totalLogs === 1 ? 'y' : 'ies' ?>
                </span>
                <div class="pagination-links">
                    <?php if ($pageNumber > 1): ?>
                        <a class="btn btn-ghost btn-small" href="adminLogs.php?page=<?= $pageNumber - 1 ?>">Previous</a>
                    <?php endif; ?>
                    <?php if ($pageNumber < $totalPages): ?>
                        <a class="btn btn-ghost btn-small" href="adminLogs.php?page=<?= $pageNumber + 1 ?>">Next</a>
                    <?php endif; ?>
                </div>
            </nav>
        <?php endif; ?>
    </main>
</div>
</body>
</html>
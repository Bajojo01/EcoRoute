<?php $current = basename($_SERVER['SCRIPT_NAME']); ?>
<aside class="sidebar">
    <a class="brand" href="dashboard.php">
        <span class="brand-mark" aria-hidden="true"></span>
        <span class="brand-name"><?= APP_NAME ?></span>
    </a>

    <nav class="nav" aria-label="Main">
        <a href="dashboard.php" class="nav-link <?= in_array($current, ['dashboard.php', 'report.php', 'resolution_proof.php']) ? 'is-active' : '' ?>">
            <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true"><path fill="currentColor" d="M4 4h7v7H4V4Zm9 0h7v7h-7V4ZM4 13h7v7H4v-7Zm9 0h7v7h-7v-7Z"/></svg>
            <span>Dashboard</span>
        </a>

        <!-- "More" menu from the mobile mock-up -->
        <details class="nav-more">
            <summary class="nav-link">
                <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true"><circle cx="5" cy="12" r="1.8" fill="currentColor"/><circle cx="12" cy="12" r="1.8" fill="currentColor"/><circle cx="19" cy="12" r="1.8" fill="currentColor"/></svg>
                <span>More</span>
            </summary>
            <div class="nav-more-menu">
                <span class="nav-user"><?= h($_SESSION['admin_name'] ?? 'Admin') ?></span>
                <a href="logout.php">Log out</a>
            </div>
        </details>
    </nav>
</aside>

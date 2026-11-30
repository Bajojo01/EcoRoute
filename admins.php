<?php
declare(strict_types=1);

require_once __DIR__ . '/functions.php';

if (!isAdminLoggedIn()) {
    header('Location: login.php');
    exit;
}

$currentAdmin = getCurrentAdmin();
$errorText    = '';
$oldInput     = [];

// ---- Create admin ----
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $oldInput = $_POST;

    if (!verifyCsrfToken($_POST['csrf'] ?? null)) {
        $errorText = 'Your session expired. Please try again.';
    } else {
        $result = createAdmin($_POST);
        if ($result['success']) {
            header('Location: admins.php?created=1');
            exit;
        }
        $errorText = (string) $result['error'];
    }
}

$justCreated = isset($_GET['created']);
$admins      = getAdmins();
$openModal   = $errorText !== '';

function oldValue(array $oldInput, string $key): string
{
    return escapeHtml((string) ($oldInput[$key] ?? ''));
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admins | EcoRoute</title>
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
            </a>
            <nav class="nav" aria-label="Main">
                <a class="nav-link" href="index.php">Dashboard</a>
                <a class="nav-link is-active" href="admins.php">Admins</a>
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
        <header class="page-head page-head-row">
            <h1>Admins</h1>
            <button type="button" class="btn btn-primary" data-open-modal="modal-create">Create admin</button>
        </header>

        <?php if ($justCreated): ?>
            <div class="alert alert-ok" role="status">Admin created.</div>
        <?php endif; ?>

        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th>Age</th>
                        <th>Gender</th>
                    </tr>
                </thead>
                <tbody>
                    <?php foreach ($admins as $admin): ?>
                        <?php
                        $fullName = trim($admin['first_name'] . ' ' . ($admin['middle_name'] ?? '') . ' ' . $admin['last_name']);
                        $isMe     = (int) $admin['user_admin_id'] === (int) $_SESSION['admin_id'];
                        ?>
                        <tr>
                            <td>
                                <strong><?= escapeHtml($fullName) ?></strong>
                                <?php if ($isMe): ?><span class="chip chip-inline">You</span><?php endif; ?>
                            </td>
                            <td>@<?= escapeHtml($admin['username']) ?></td>
                            <td><?= escapeHtml($admin['email']) ?></td>
                            <td class="cell-nowrap"><?= escapeHtml($admin['phone_number']) ?></td>
                            <td><?= $admin['age'] !== null ? (int) $admin['age'] : '' ?></td>
                            <td><?= escapeHtml($admin['gender'] ?? '') ?></td>
                        </tr>
                    <?php endforeach; ?>
                </tbody>
            </table>
        </div>
    </main>
</div>

<!-- Create admin popup -->
<div class="modal-backdrop" id="modal-create" <?= $openModal ? '' : 'hidden' ?>>
    <form class="modal modal-wide" method="post" action="admins.php" role="dialog" aria-modal="true" aria-labelledby="create-title">
        <h2 id="create-title" class="modal-title">Create admin</h2>

        <?php if ($errorText !== ''): ?>
            <div class="alert" role="alert"><?= escapeHtml($errorText) ?></div>
        <?php endif; ?>

        <input type="hidden" name="csrf" value="<?= escapeHtml(generateCsrfToken()) ?>">

        <div class="form-grid">
            <label class="field">
                <span class="field-label">First name</span>
                <input type="text" name="first_name" value="<?= oldValue($oldInput, 'first_name') ?>" required>
            </label>
            <label class="field">
                <span class="field-label">Middle name (optional)</span>
                <input type="text" name="middle_name" value="<?= oldValue($oldInput, 'middle_name') ?>">
            </label>
            <label class="field">
                <span class="field-label">Last name</span>
                <input type="text" name="last_name" value="<?= oldValue($oldInput, 'last_name') ?>" required>
            </label>
            <label class="field">
                <span class="field-label">Username</span>
                <input type="text" name="username" value="<?= oldValue($oldInput, 'username') ?>" autocomplete="off" required>
            </label>
            <label class="field">
                <span class="field-label">Email</span>
                <input type="email" name="email" value="<?= oldValue($oldInput, 'email') ?>" required>
            </label>
            <label class="field">
                <span class="field-label">Phone number</span>
                <input type="tel" name="phone_number" value="<?= oldValue($oldInput, 'phone_number') ?>" required>
            </label>
            <label class="field">
                <span class="field-label">Age (optional)</span>
                <input type="number" name="age" min="0" max="99" value="<?= oldValue($oldInput, 'age') ?>">
            </label>
            <label class="field">
                <span class="field-label">Gender (optional)</span>
                <select name="gender">
                    <option value="">Prefer not to say</option>
                    <?php foreach (['Male', 'Female', 'Other'] as $genderOption): ?>
                        <option value="<?= $genderOption ?>" <?= ($oldInput['gender'] ?? '') === $genderOption ? 'selected' : '' ?>><?= $genderOption ?></option>
                    <?php endforeach; ?>
                </select>
            </label>
            <label class="field form-wide">
                <span class="field-label">Password (at least 8 characters)</span>
                <input type="password" name="password" autocomplete="new-password" minlength="8" required>
            </label>
        </div>

        <div class="modal-actions">
            <button type="submit" class="btn btn-primary btn-block">Create admin</button>
            <button type="button" class="btn btn-ghost btn-block" data-close-modal>Cancel</button>
        </div>
    </form>
</div>

<script>
(function () {
    function openModal(id) {
        var el = document.getElementById(id);
        if (!el) return;
        el.hidden = false;
        var first = el.querySelector('input:not([type=hidden]), select, button');
        if (first) first.focus();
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
})();
</script>
</body>
</html>
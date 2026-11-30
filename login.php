<?php
declare(strict_types=1);

require_once __DIR__ . '/functions.php';

if (isAdminLoggedIn()) {
    header('Location: index.php');
    exit;
}

$errorText = '';
$username  = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = trim((string) ($_POST['username'] ?? ''));

    if (!verifyCsrfToken($_POST['csrf'] ?? null)) {
        $errorText = 'Your session expired. Please try again.';
    } elseif (adminLogin($username, (string) ($_POST['password'] ?? ''))) {
        header('Location: index.php');
        exit;
    } else {
        $errorText = 'Username or password is incorrect.';
    }
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin log in | EcoRoute</title>
    <link rel="icon" href="assets/logo.png">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="style.css">
    <link rel="stylesheet" href="admin.css">
</head>
<body class="page-auth">
<div class="auth-wrap">
    <section class="auth-aside">
        <img class="brand-logo brand-logo-lg" src="assets/logo.png" alt="EcoRoute logo">
        <h1 class="auth-brand">EcoRoute</h1>
        <p>Review waste reports from every barangay, track cleanups, and close them out with proof.</p>
    </section>

    <section class="auth-panel">
        <form class="auth-form" method="post" action="login.php" novalidate>
            <h2>Admin log in</h2>

            <?php if ($errorText !== ''): ?>
                <div class="alert" role="alert"><?= escapeHtml($errorText) ?></div>
            <?php endif; ?>

            <input type="hidden" name="csrf" value="<?= escapeHtml(generateCsrfToken()) ?>">

            <label class="field">
                <span class="field-label">Username</span>
                <input type="text" name="username" value="<?= escapeHtml($username) ?>" autocomplete="username" required autofocus>
            </label>

            <label class="field">
                <span class="field-label">Password</span>
                <input type="password" name="password" autocomplete="current-password" required>
            </label>

            <button type="submit" class="btn btn-primary btn-block">Log in</button>
        </form>
    </section>
</div>
</body>
</html>
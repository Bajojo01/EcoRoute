<?php
require __DIR__ . '/includes/auth.php';

$pageTitle   = 'Forgot password';
$bodyClass   = 'page-auth';
$hideSidebar = true;
include __DIR__ . '/includes/header.php';
?>
<div class="auth-wrap">
    <section class="auth-aside">
        <span class="brand-mark brand-mark-lg" aria-hidden="true"></span>
        <h1 class="auth-brand"><?= APP_NAME ?></h1>
        <p>Review waste reports from every barangay, track cleanups, and close them out with proof.</p>
    </section>

    <section class="auth-panel">
        <div class="auth-form">
            <h2>Forgot password?</h2>
            <p class="muted">Password resets are handled by your EcoRoute system administrator. Ask them to set a new password for your account, then log in again.</p>
            <a class="btn btn-primary btn-block" href="login.php">Back to log in</a>
        </div>
    </section>
</div>
<?php include __DIR__ . '/includes/footer.php'; ?>

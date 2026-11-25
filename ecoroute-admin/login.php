<?php
require __DIR__ . '/includes/auth.php';

if (is_logged_in()) {
    redirect('dashboard.php');
}

$error = '';
$email = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $email = trim($_POST['email'] ?? '');
    if (!csrf_check($_POST['csrf'] ?? '')) {
        $error = 'Your session expired. Please try again.';
    } elseif (attempt_login($email, $_POST['password'] ?? '')) {
        redirect('dashboard.php');
    } else {
        $error = 'Email or password is incorrect.';
    }
}

$pageTitle   = 'Admin log in';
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
        <form class="auth-form" method="post" action="login.php" novalidate>
            <h2>Admin log in</h2>

            <?php if ($error): ?>
                <div class="alert" role="alert"><?= h($error) ?></div>
            <?php endif; ?>

            <input type="hidden" name="csrf" value="<?= h(csrf_token()) ?>">

            <label class="field">
                <span class="field-label">Email</span>
                <input type="email" name="email" value="<?= h($email) ?>" autocomplete="username" required autofocus>
            </label>

            <label class="field">
                <span class="field-label">Password</span>
                <input type="password" name="password" autocomplete="current-password" required>
            </label>

            <a class="link-right" href="forgot_password.php">Forgot password?</a>

            <button type="submit" class="btn btn-primary btn-block">Log in</button>
        </form>
    </section>
</div>
<?php include __DIR__ . '/includes/footer.php'; ?>

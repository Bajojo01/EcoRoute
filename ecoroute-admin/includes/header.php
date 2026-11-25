<?php
/**
 * Expects (optional): $pageTitle, $bodyClass, $hideSidebar, $useLeaflet
 */
$pageTitle   = $pageTitle   ?? 'Dashboard';
$bodyClass   = $bodyClass   ?? '';
$hideSidebar = $hideSidebar ?? false;
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><?= h($pageTitle) ?> | <?= APP_NAME ?></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/style.css">
    <?php if (!empty($useLeaflet)): ?>
        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
    <?php endif; ?>
</head>
<body class="<?= h($bodyClass) ?>">
<?php if (!$hideSidebar): ?>
<div class="app">
    <?php include __DIR__ . '/sidebar.php'; ?>
    <main class="main">
<?php endif; ?>

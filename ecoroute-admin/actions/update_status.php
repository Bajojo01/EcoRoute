<?php
require __DIR__ . '/../includes/auth.php';
require_login();

if ($_SERVER['REQUEST_METHOD'] !== 'POST' || !csrf_check($_POST['csrf'] ?? '')) {
    redirect('../dashboard.php');
}

$id     = (int) ($_POST['id'] ?? 0);
$status = $_POST['status'] ?? '';
$notes  = trim($_POST['notes'] ?? '');

$report = find_report($id);
if (!$report) {
    redirect('../dashboard.php');
}
if (!isset(STATUSES[$status])) {
    redirect("../report.php?id=$id");
}

$proofName = $report['proof_photo'];

// "Resolved" needs a photo as proof
if ($status === 'resolved') {
    $file = $_FILES['proof'] ?? null;

    if (!$file || $file['error'] === UPLOAD_ERR_NO_FILE) {
        redirect("../resolution_proof.php?id=$id&error=proof");
    }

    $allowed = ['image/jpeg' => 'jpg', 'image/png' => 'png', 'image/webp' => 'webp'];
    $mime    = $file['error'] === UPLOAD_ERR_OK ? (new finfo(FILEINFO_MIME_TYPE))->file($file['tmp_name']) : '';

    if ($file['error'] !== UPLOAD_ERR_OK || $file['size'] > MAX_UPLOAD_BYTES || !isset($allowed[$mime])) {
        redirect("../resolution_proof.php?id=$id&error=file");
    }

    if (!is_dir(UPLOAD_DIR)) {
        mkdir(UPLOAD_DIR, 0775, true);
    }
    $proofName = 'proof_' . $id . '_' . bin2hex(random_bytes(8)) . '.' . $allowed[$mime];
    if (!move_uploaded_file($file['tmp_name'], UPLOAD_DIR . $proofName)) {
        redirect("../resolution_proof.php?id=$id&error=file");
    }
}

$stmt = db()->prepare("UPDATE reports
    SET status = ?, notes = ?, proof_photo = ?, updated_at = ?
    WHERE id = ?");
$stmt->execute([
    $status,
    $notes !== '' ? $notes : $report['notes'],
    $proofName,
    date('Y-m-d H:i:s'),
    $id,
]);

redirect("../report.php?id=$id&updated=1");

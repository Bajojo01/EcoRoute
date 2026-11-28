<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

// use camelCase for variable names
// use $_SESSION['admin_id'] for the current logged admin

const REPORT_STATUSES = ['Pending', 'Under Review', 'In Progress', 'Resolved', 'Not Found'];
const DISPLAY_TIMEZONE = 'Asia/Manila';

function startSecureSession(): void
{
    if (session_status() === PHP_SESSION_ACTIVE) return;

    session_set_cookie_params([
        'lifetime' => 0,
        'path'     => '/',
        'httponly' => true,
        'samesite' => 'Lax',
        'secure'   => !empty($_SERVER['HTTPS']),
    ]);
    session_start();
}
// Convert a database timestamp to a readable local time.
function formatDateTime(?string $timestamp, string $format = 'M d, Y h:i A'): string
{
    if (!$timestamp) return '';
    $date = new DateTime($timestamp);
    $date->setTimezone(new DateTimeZone(DISPLAY_TIMEZONE));
    return $date->format($format);
}

// Full public URL of a report image (accepts a full URL or a path inside the report-photos bucket).
function getReportImageUrl(?string $img): string
{
    if ($img === null || $img === '') return '';
    if (preg_match('#^https?://#i', $img)) return $img;

    if (!isset($_ENV['SUPABASE_URL'])) db();
    $baseUrl = rtrim($_ENV['SUPABASE_URL'] ?? '', '/');
    return $baseUrl . '/storage/v1/object/public/report-photos/' . ltrim($img, '/');
}

function adminLogin(string $username, string $password): bool
{
    $stmt = db()->prepare(
        'SELECT user_admin_id, first_name, last_name, password
           FROM eco_route.user_admin_tbl
          WHERE lower(username) = lower(:username)
          LIMIT 1'
    );
    $stmt->execute(['username' => trim($username)]);
    $admin = $stmt->fetch();

    if (!$admin || !password_verify($password, $admin['password'])) {
        return false;
    }

    if (password_needs_rehash($admin['password'], PASSWORD_DEFAULT)) {
        $update = db()->prepare('UPDATE eco_route.user_admin_tbl SET password = :password WHERE user_admin_id = :id');
        $update->execute([
            'password' => password_hash($password, PASSWORD_DEFAULT),
            'id' => $admin['user_admin_id'],
        ]);
    }
    session_regenerate_id(true);
    $_SESSION['admin_id']   = (int) $admin['user_admin_id'];
    return true;
}

function adminLogout(): void
{
    $_SESSION = [];
    if (ini_get('session.use_cookies')) {
        $params = session_get_cookie_params();
        setcookie(session_name(), '', time() - 42000, $params['path'], $params['domain'], $params['secure'], $params['httponly']);
    }
    session_destroy();
}

function isAdminLoggedIn(): bool
{
    return !empty($_SESSION['admin_id']);
}

function getCurrentAdmin(): ?array
{
    if (!isAdminLoggedIn()) return null;
    return getAdminById((int) $_SESSION['admin_id']);
}

// DASHBOARD
function getReportCountsByStatus(): array
{
    $counts = array_fill_keys(REPORT_STATUSES, 0);
    $rows = db()->query('SELECT status, count(*) AS total FROM eco_route.waste_report_tbl GROUP BY status')->fetchAll();

    foreach ($rows as $row) {
        $counts[$row['status']] = (int) $row['total'];
    }
    return $counts;
}

function getTotalReports(): int
{
    return (int) db()->query('SELECT count(*) FROM eco_route.waste_report_tbl')->fetchColumn();
}

// Use this to get report per category
function getReportsByCategory(): array
{
    return db()->query(
        'SELECT category, count(*)::int AS total
           FROM eco_route.waste_report_tbl
          GROUP BY category
          ORDER BY total DESC'
    )->fetchAll();
}

// For the visual analysis (line chart): reports submitted per day, last N days.
function getReportsPerDay(int $days = 30): array
{
    $stmt = db()->prepare(
        "SELECT to_char(date_trunc('day', date_time_submitted AT TIME ZONE 'Asia/Manila'), 'YYYY-MM-DD') AS day,
                count(*)::int AS total
           FROM eco_route.waste_report_tbl
          WHERE date_time_submitted >= now() - make_interval(days => CAST(:days AS integer))
          GROUP BY 1
          ORDER BY 1"
    );
    $stmt->execute(['days' => $days]);
    return $stmt->fetchAll();
}

function getReportsByVolume(): array
{
    return db()->query(
        'SELECT estimated_volume, count(*)::int AS total
           FROM eco_route.waste_report_tbl
          GROUP BY estimated_volume
          ORDER BY total DESC'
    )->fetchAll();
}

// dashboard data
function getDashboardData(int $days = 30): array
{
    return [
        'totalReports'   => getTotalReports(),
        'statusCounts'   => getReportCountsByStatus(),
        'byCategory'     => getReportsByCategory(),
        'byVolume'       => getReportsByVolume(),
        'reportsPerDay'  => getReportsPerDay($days),
    ];
}

// REPORTS LISTS AND REVIEWS

// Report Filter
function buildReportFilter(array $filters): array
{
    $conditions = [];
    $params = [];

    if (!empty($filters['status']) && in_array($filters['status'], REPORT_STATUSES, true)) {
        $conditions[] = 'r.status = :status';
        $params['status'] = $filters['status'];
    }

    if (!empty($filters['search'])) {
        $conditions[] = '(CAST(r.report_id AS text) = :exact
                          OR r.category ILIKE :like
                          OR r.location_address ILIKE :like
                          OR u.username ILIKE :like)';
        $params['exact'] = trim($filters['search']);
        $params['like']  = '%' . trim($filters['search']) . '%';
    }

    $where = $conditions ? 'WHERE ' . implode(' AND ', $conditions) : '';
    return [$where, $params];
}
//  Get all reports
function getReports(array $filters = [], int $limit = 20, int $offset = 0): array
{
    [$where, $params] = buildReportFilter($filters);

    $stmt = db()->prepare(
        "SELECT r.report_id, r.category, r.estimated_volume, r.status,
                r.date_time_submitted, r.location_address, u.username AS reporter
           FROM eco_route.waste_report_tbl r
           LEFT JOIN eco_route.user_tbl u ON u.user_id = r.user_id_report
           $where
          ORDER BY r.date_time_submitted DESC
          LIMIT :limit OFFSET :offset"
    );
    foreach ($params as $key => $value) {
        $stmt->bindValue($key, $value);
    }
    $stmt->bindValue('limit', $limit, PDO::PARAM_INT);
    $stmt->bindValue('offset', $offset, PDO::PARAM_INT);
    $stmt->execute();
    return $stmt->fetchAll();
}
// Count reports
function countReports(array $filters = []): int
{
    [$where, $params] = buildReportFilter($filters);

    $stmt = db()->prepare(
        "SELECT count(*)
           FROM eco_route.waste_report_tbl r
           LEFT JOIN eco_route.user_tbl u ON u.user_id = r.user_id_report
           $where"
    );
    $stmt->execute($params);
    return (int) $stmt->fetchColumn();
}

// Full details for reportReview.php (null if the ID does not exist).
function getReportById(int $reportId): ?array
{
    $stmt = db()->prepare(
        'SELECT r.*, u.username AS reporter, u.email AS reporter_email
           FROM eco_route.waste_report_tbl r
           LEFT JOIN eco_route.user_tbl u ON u.user_id = r.user_id_report
          WHERE r.report_id = :id'
    );
    $stmt->execute(['id' => $reportId]);
    $report = $stmt->fetch();

    return $report ?: null;
}

// Status history of reports and who changed it
function getReportHistory(int $reportId): array
{
    $stmt = db()->prepare(
        "SELECT a.status_changed, a.date_time,
                coalesce(ad.first_name || ' ' || ad.last_name, 'Deleted admin') AS admin_name
           FROM eco_route.report_changes_audit_tbl a
           LEFT JOIN eco_route.user_admin_tbl ad ON ad.user_admin_id = a.user_admin_id
          WHERE a.report_id = :id
          ORDER BY a.date_time DESC"
    );
    $stmt->execute(['id' => $reportId]);
    return $stmt->fetchAll();
}

function updateReportStatus(int $reportId, string $newStatus, int $adminId, ?string $resolutionProof = null): array
{
    if (!in_array($newStatus, REPORT_STATUSES, true)) {
        return ['success' => false, 'error' => 'Invalid status.'];
    }
    if ($newStatus === 'Resolved' && empty($resolutionProof)) {
        return ['success' => false, 'error' => 'Resolution proof is required to resolve a report.'];
    }

    $pdo = db();
    try {
        $pdo->beginTransaction();

        $stmt = $pdo->prepare('SELECT status FROM eco_route.waste_report_tbl WHERE report_id = :id FOR UPDATE');
        $stmt->execute(['id' => $reportId]);
        $currentStatus = $stmt->fetchColumn();

        if ($currentStatus === false) {
            $pdo->rollBack();
            return ['success' => false, 'error' => 'Report not found.'];
        }
        if ($currentStatus === $newStatus) {
            $pdo->rollBack();
            return ['success' => false, 'error' => 'The report already has that status.'];
        }

        $update = $pdo->prepare(
            'UPDATE eco_route.waste_report_tbl
                SET status = :status,
                    resolution_proof = CASE WHEN :status2 = \'Resolved\' THEN :proof ELSE resolution_proof END
              WHERE report_id = :id'
        );
        $update->execute([
            'status'  => $newStatus,
            'status2' => $newStatus,
            'proof'   => $resolutionProof,
            'id'      => $reportId,
        ]);

        $audit = $pdo->prepare(
            'INSERT INTO eco_route.report_changes_audit_tbl (report_id, user_admin_id, status_changed)
             VALUES (:report, :admin, :status)'
        );
        $audit->execute(['report' => $reportId, 'admin' => $adminId, 'status' => $newStatus]);

        $pdo->commit();
        return ['success' => true, 'error' => null];
    } catch (PDOException $ex) {
        if ($pdo->inTransaction()) $pdo->rollBack();
        error_log('updateReportStatus: ' . $ex->getMessage());
        return ['success' => false, 'error' => 'Could not update the report. Please try again.'];
    }
}

// ADMIN LOGSS

function getAuditLogs(int $limit = 50, int $offset = 0): array
{
    $stmt = db()->prepare(
        "SELECT a.report_audit_id, a.report_id, a.status_changed, a.date_time,
                coalesce(ad.first_name || ' ' || ad.last_name, 'Deleted admin') AS admin_name
           FROM eco_route.report_changes_audit_tbl a
           LEFT JOIN eco_route.user_admin_tbl ad ON ad.user_admin_id = a.user_admin_id
          ORDER BY a.date_time DESC
          LIMIT :limit OFFSET :offset"
    );
    $stmt->bindValue('limit', $limit, PDO::PARAM_INT);
    $stmt->bindValue('offset', $offset, PDO::PARAM_INT);
    $stmt->execute();
    return $stmt->fetchAll();
}

function countAuditLogs(): int
{
    return (int) db()->query('SELECT count(*) FROM eco_route.report_changes_audit_tbl')->fetchColumn();
}

// Admin Management
function getAdmins(): array
{
    return db()->query(
        'SELECT user_admin_id, username, first_name, middle_name, last_name, email, phone_number, age, gender
           FROM eco_route.user_admin_tbl
          ORDER BY last_name, first_name'
    )->fetchAll();
}

function getAdminById(int $adminId): ?array
{
    $stmt = db()->prepare(
        'SELECT user_admin_id, username, first_name, middle_name, last_name, email, phone_number, age, gender
           FROM eco_route.user_admin_tbl
          WHERE user_admin_id = :id'
    );
    $stmt->execute(['id' => $adminId]);
    $admin = $stmt->fetch();

    return $admin ?: null;
}
// Create Admin
function createAdmin(array $data): array
{
    $username  = trim($data['username'] ?? '');
    $password  = (string) ($data['password'] ?? '');
    $firstName = trim($data['first_name'] ?? '');
    $lastName  = trim($data['last_name'] ?? '');
    $middle    = trim($data['middle_name'] ?? '');
    $email     = trim($data['email'] ?? '');
    $phone     = trim($data['phone_number'] ?? '');
    $gender    = trim($data['gender'] ?? '');
    $age       = ($data['age'] ?? '') === '' ? null : (int) $data['age'];

    if ($username === '' || $firstName === '' || $lastName === '' || $email === '' || $phone === '') {
        return ['success' => false, 'error' => 'Please fill in all required fields.', 'id' => null];
    }
    if (!preg_match('/^[A-Za-z0-9_.]{3,50}$/', $username)) {
        return ['success' => false, 'error' => 'Username must be 3-50 characters (letters, numbers, _ or .).', 'id' => null];
    }
    if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        return ['success' => false, 'error' => 'Invalid email address.', 'id' => null];
    }
    if (strlen($password) < 8) {
        return ['success' => false, 'error' => 'Password must be at least 8 characters.', 'id' => null];
    }
    if ($age !== null && ($age < 0 || $age > 99)) {
        return ['success' => false, 'error' => 'Age must be between 0 and 99.', 'id' => null];
    }

    try {
        $stmt = db()->prepare(
            'INSERT INTO eco_route.user_admin_tbl
                (username, password, first_name, middle_name, last_name, email, phone_number, age, gender)
             VALUES (:username, :password, :first, :middle, :last, :email, :phone, :age, :gender)
             RETURNING user_admin_id'
        );
        $stmt->bindValue('username', $username);
        $stmt->bindValue('password', password_hash($password, PASSWORD_DEFAULT));
        $stmt->bindValue('first', $firstName);
        $stmt->bindValue('middle', $middle !== '' ? $middle : null);
        $stmt->bindValue('last', $lastName);
        $stmt->bindValue('email', $email);
        $stmt->bindValue('phone', $phone);
        $stmt->bindValue('age', $age, $age === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $stmt->bindValue('gender', $gender !== '' ? $gender : null);
        $stmt->execute();

        return ['success' => true, 'error' => null, 'id' => (int) $stmt->fetchColumn()];
    } catch (PDOException $ex) {
        if ($ex->getCode() === '23505') { // unique violation
            return ['success' => false, 'error' => 'That username or email is already in use.', 'id' => null];
        }
        error_log('createAdmin: ' . $ex->getMessage());
        return ['success' => false, 'error' => 'Could not create the admin. Please try again.', 'id' => null];
    }
}

// PAGE HELPERS (used by index.php, reportReview.php and adminLogs.php)

// Safe output for HTML.
function escapeHtml(?string $value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES, 'UTF-8');
}

// 'Under Review' -> 'under-review' (matches the .status-* CSS classes).
function statusSlug(string $status): string
{
    return strtolower(str_replace(' ', '-', trim($status)));
}

function generateCsrfToken(): string
{
    if (empty($_SESSION['csrfToken'])) {
        $_SESSION['csrfToken'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['csrfToken'];
}

function verifyCsrfToken(?string $token): bool
{
    return !empty($_SESSION['csrfToken']) && hash_equals($_SESSION['csrfToken'], (string) $token);
}

/**
 * Uploads a resolution proof photo to the Supabase "report-photos" bucket.
 * Needs SUPABASE_URL and SUPABASE_SERVICE_KEY in your environment.
 * Returns ['success' => bool, 'path' => ?string, 'error' => ?string].
 */
function uploadResolutionProof(?array $file, int $reportId): array
{
    if ($file === null || ($file['error'] ?? UPLOAD_ERR_NO_FILE) === UPLOAD_ERR_NO_FILE) {
        return ['success' => false, 'path' => null, 'error' => 'Resolution proof is required to resolve a report.'];
    }
    if ($file['error'] !== UPLOAD_ERR_OK || $file['size'] > 5 * 1024 * 1024) {
        return ['success' => false, 'path' => null, 'error' => 'The photo could not be uploaded. Use a JPG, PNG or WebP image under 5 MB.'];
    }

    $allowedTypes = ['image/jpeg' => 'jpg', 'image/png' => 'png', 'image/webp' => 'webp'];
    $mimeType = (new finfo(FILEINFO_MIME_TYPE))->file($file['tmp_name']);
    if (!isset($allowedTypes[$mimeType])) {
        return ['success' => false, 'path' => null, 'error' => 'Only JPG, PNG or WebP images are allowed.'];
    }

    if (!isset($_ENV['SUPABASE_URL'])) db();
    $baseUrl    = rtrim($_ENV['SUPABASE_URL'] ?? '', '/');
    $serviceKey = $_ENV['SUPABASE_SERVICE_KEY'] ?? '';
    if ($baseUrl === '' || $serviceKey === '') {
        error_log('uploadResolutionProof: SUPABASE_URL or SUPABASE_SERVICE_KEY is missing.');
        return ['success' => false, 'path' => null, 'error' => 'Photo storage is not configured.'];
    }

    $objectPath = 'resolution-proof/report-' . $reportId . '-' . bin2hex(random_bytes(8)) . '.' . $allowedTypes[$mimeType];

    $curl = curl_init($baseUrl . '/storage/v1/object/report-photos/' . $objectPath);
    curl_setopt_array($curl, [
        CURLOPT_POST           => true,
        CURLOPT_POSTFIELDS     => file_get_contents($file['tmp_name']),
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_TIMEOUT        => 30,
        CURLOPT_HTTPHEADER     => [
            'Authorization: Bearer ' . $serviceKey,
            'apikey: ' . $serviceKey,
            'Content-Type: ' . $mimeType,
        ],
    ]);
    $response   = curl_exec($curl);
    $statusCode = (int) curl_getinfo($curl, CURLINFO_HTTP_CODE);
    $curlError  = curl_error($curl);   // empty if curl itself worked, otherwise says why it failed
    curl_close($curl);

    if ($statusCode < 200 || $statusCode >= 300) {
        // check your PHP error log for this line if the upload fails
        error_log('uploadResolutionProof: HTTP ' . $statusCode . ' ' . $curlError . ' ' . (string) $response);
        return ['success' => false, 'path' => null, 'error' => 'The photo could not be uploaded. Please try again.'];
    }

    // Save the FULL public link, not just the path.
    // The Android app loads resolution_proof directly as an image URL,
    // and getReportImageUrl() leaves full URLs unchanged, so the website works too.
    $publicUrl = $baseUrl . '/storage/v1/object/public/report-photos/' . $objectPath;

    return ['success' => true, 'path' => $publicUrl, 'error' => null];
}

startSecureSession();
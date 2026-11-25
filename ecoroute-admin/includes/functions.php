<?php
require_once __DIR__ . '/../config/config.php';
require_once __DIR__ . '/../config/db.php';

function h($value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES, 'UTF-8');
}

function redirect(string $url): void
{
    header('Location: ' . $url);
    exit;
}

/* ---------- CSRF ---------- */

function csrf_token(): string
{
    if (empty($_SESSION['csrf'])) {
        $_SESSION['csrf'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['csrf'];
}

function csrf_check($token): bool
{
    return !empty($_SESSION['csrf']) && hash_equals($_SESSION['csrf'], (string) $token);
}

/* ---------- Formatting ---------- */

function report_code(int $id): string
{
    return sprintf('ECO-%04d', $id);
}

function format_dt(?string $dt): string
{
    return $dt ? date('M j, Y, g:i A', strtotime($dt)) : '-';
}

function status_badge(string $status): string
{
    $s = STATUSES[$status] ?? ['label' => ucfirst($status), 'color' => '#8A918C'];
    return '<span class="badge" style="--c:' . h($s['color']) . '">' . h($s['label']) . '</span>';
}

/* ---------- Data access ---------- */

function all_barangays(): array
{
    return db()->query("SELECT name FROM barangays ORDER BY id")->fetchAll(PDO::FETCH_COLUMN);
}

/** Keeps only barangay names that really exist. */
function clean_barangay_filter($input): array
{
    if (!is_array($input)) {
        return [];
    }
    return array_values(array_intersect($input, all_barangays()));
}

function barangay_where(array $selected): array
{
    if (!$selected) {
        return ['', []];
    }
    $marks = implode(',', array_fill(0, count($selected), '?'));
    return ["WHERE barangay IN ($marks)", $selected];
}

function status_counts(array $selected): array
{
    $counts = array_fill_keys(array_keys(STATUSES), 0);
    [$where, $params] = barangay_where($selected);
    $stmt = db()->prepare("SELECT status, COUNT(*) AS n FROM reports $where GROUP BY status");
    $stmt->execute($params);
    foreach ($stmt->fetchAll() as $row) {
        if (isset($counts[$row['status']])) {
            $counts[$row['status']] = (int) $row['n'];
        }
    }
    return $counts;
}

function list_reports(array $selected): array
{
    [$where, $params] = barangay_where($selected);
    $stmt = db()->prepare("SELECT * FROM reports $where ORDER BY submitted_at DESC");
    $stmt->execute($params);
    return $stmt->fetchAll();
}

function find_report(int $id): ?array
{
    $stmt = db()->prepare("SELECT * FROM reports WHERE id = ?");
    $stmt->execute([$id]);
    return $stmt->fetch() ?: null;
}

function filter_label(array $selected): string
{
    if (!$selected) {
        return 'All barangays';
    }
    return count($selected) === 1 ? $selected[0] : count($selected) . ' barangays';
}

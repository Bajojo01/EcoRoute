<?php
require_once __DIR__ . '/config.php';

/**
 * Returns a shared PDO connection (SQLite).
 * The database file, tables and demo data are created on first run.
 */
function db(): PDO
{
    static $pdo = null;
    if ($pdo !== null) {
        return $pdo;
    }

    $dir  = __DIR__ . '/../database';
    $file = $dir . '/ecoroute.sqlite';
    if (!is_dir($dir)) {
        mkdir($dir, 0775, true);
    }
    $isNew = !file_exists($file);

    $pdo = new PDO('sqlite:' . $file);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    $pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);

    if ($isNew) {
        create_schema($pdo);
        seed_demo_data($pdo);
    }
    return $pdo;
}

function create_schema(PDO $pdo): void
{
    $pdo->exec("CREATE TABLE admins (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        email TEXT NOT NULL UNIQUE,
        password_hash TEXT NOT NULL
    )");

    $pdo->exec("CREATE TABLE barangays (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL UNIQUE
    )");

    $pdo->exec("CREATE TABLE reports (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        barangay TEXT NOT NULL,
        location TEXT NOT NULL,
        category TEXT NOT NULL,
        est_volume TEXT NOT NULL,
        latitude REAL,
        longitude REAL,
        status TEXT NOT NULL DEFAULT 'pending',
        notes TEXT DEFAULT '',
        photo TEXT,
        proof_photo TEXT,
        submitted_at TEXT NOT NULL,
        updated_at TEXT
    )");
}

function seed_demo_data(PDO $pdo): void
{
    // Demo admin – change this after your first login
    $pdo->prepare("INSERT INTO admins (name, email, password_hash) VALUES (?, ?, ?)")
        ->execute(['EcoRoute Admin', 'admin@ecoroute.com', password_hash('admin123', PASSWORD_DEFAULT)]);

    $stmt = $pdo->prepare("INSERT INTO barangays (name) VALUES (?)");
    for ($i = 1; $i <= 8; $i++) {
        $stmt->execute(["Barangay $i"]);
    }

    $rows = [
        // barangay, street, category, volume, lat, lng, status, hours ago
        ['Barangay 1', 'Mabini St. corner Rizal Ave.', 'Illegal dumping',   'Large',  14.6760, 121.0437, 'pending',      3],
        ['Barangay 2', 'Near the public market',       'Overflowing bin',   'Medium', 14.6801, 121.0512, 'pending',      9],
        ['Barangay 3', 'Creek side, Sampaguita St.',   'Clogged drain',     'Medium', 14.6712, 121.0389, 'pending',      20],
        ['Barangay 4', 'Covered court entrance',       'Missed collection', 'Small',  14.6655, 121.0476, 'under_review', 30],
        ['Barangay 5', 'Behind the elementary school', 'Burning waste',     'Small',  14.6842, 121.0355, 'under_review', 41],
        ['Barangay 6', 'Aguinaldo Ave. bus stop',      'Illegal dumping',   'Large',  14.6731, 121.0561, 'in_progress',  52],
        ['Barangay 7', 'Kalayaan Rd. footbridge',      'Overflowing bin',   'Medium', 14.6689, 121.0420, 'in_progress',  70],
        ['Barangay 8', 'Purok 4 alley',                'Missed collection', 'Medium', 14.6774, 121.0498, 'in_progress',  80],
        ['Barangay 2', 'Barangay hall parking',        'Overflowing bin',   'Small',  14.6805, 121.0520, 'resolved',     120],
        ['Barangay 6', 'Vacant lot on Luna St.',       'Illegal dumping',   'Large',  14.6738, 121.0575, 'not_found',    150],
    ];

    $ins = $pdo->prepare("INSERT INTO reports
        (barangay, location, category, est_volume, latitude, longitude, status, submitted_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
    foreach ($rows as $r) {
        $ins->execute([$r[0], $r[1], $r[2], $r[3], $r[4], $r[5], $r[6], date('Y-m-d H:i:s', strtotime("-{$r[7]} hours"))]);
    }
}

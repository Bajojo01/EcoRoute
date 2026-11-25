<?php
/**
 * EcoRoute admin – global settings
 */
const APP_NAME = 'EcoRoute';
const UPLOAD_DIR = __DIR__ . '/../uploads/proofs/';
const UPLOAD_URL = 'uploads/proofs/';
const MAX_UPLOAD_BYTES = 5 * 1024 * 1024; // 5 MB

// Status key => label + colour (used by badges and the pie chart)
const STATUSES = [
    'pending'      => ['label' => 'Pending',      'color' => '#C98A1B'],
    'under_review' => ['label' => 'Under review', 'color' => '#3A6EA5'],
    'in_progress'  => ['label' => 'In progress',  'color' => '#7A5BA8'],
    'resolved'     => ['label' => 'Resolved',     'color' => '#3F8F5B'],
    'not_found'    => ['label' => 'Not found',    'color' => '#8A918C'],
];

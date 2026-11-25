<?php
require __DIR__ . '/includes/auth.php';
logout();
redirect('login.php');

<?php
/**
 * Optional: $extraScripts = ['assets/js/dashboard.js'];  $useLeaflet = true;
 */
$hideSidebar = $hideSidebar ?? false;
?>
<?php if (!$hideSidebar): ?>
    </main>
</div>
<?php endif; ?>

<?php if (!empty($useLeaflet)): ?>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<?php endif; ?>
<script src="assets/js/main.js"></script>
<?php foreach (($extraScripts ?? []) as $src): ?>
    <script src="<?= h($src) ?>"></script>
<?php endforeach; ?>
</body>
</html>

<?php /** Needs: $barangays (all), $selected (array of chosen names) */ ?>
<div class="modal-backdrop" id="modal-location" hidden>
    <form class="modal" method="get" action="dashboard.php" role="dialog" aria-modal="true" aria-labelledby="loc-title">
        <h2 id="loc-title" class="modal-title">Filter location</h2>
        <div class="check-list" id="locationList">
            <label class="check-row">
                <input type="checkbox" id="allBarangays" <?= $selected ? '' : 'checked' ?>>
                <span>All barangays</span>
            </label>
            <?php foreach ($barangays as $b): ?>
                <label class="check-row">
                    <input type="checkbox" name="locations[]" value="<?= h($b) ?>" <?= in_array($b, $selected, true) ? 'checked' : '' ?>>
                    <span><?= h($b) ?></span>
                </label>
            <?php endforeach; ?>
        </div>
        <div class="modal-actions">
            <button type="submit" class="btn btn-primary btn-block">Apply</button>
            <button type="button" class="btn btn-ghost btn-block" data-close-modal>Cancel</button>
        </div>
    </form>
</div>

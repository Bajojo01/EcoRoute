<?php /** Needs: $report */ ?>
<div class="modal-backdrop" id="modal-status" hidden>
    <div class="modal" role="dialog" aria-modal="true" aria-labelledby="status-title">
        <h2 id="status-title" class="modal-title">Change status</h2>
        <div class="check-list">
            <?php foreach (STATUSES as $key => $s): ?>
                <label class="check-row">
                    <input type="radio" name="new_status" value="<?= h($key) ?>" <?= $report['status'] === $key ? 'checked' : '' ?>>
                    <span class="dot" style="--c:<?= h($s['color']) ?>"></span>
                    <span><?= h($s['label']) ?></span>
                </label>
            <?php endforeach; ?>
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-primary btn-block" id="saveStatus">Save</button>
            <button type="button" class="btn btn-ghost btn-block" data-close-modal>Cancel</button>
        </div>
    </div>
</div>

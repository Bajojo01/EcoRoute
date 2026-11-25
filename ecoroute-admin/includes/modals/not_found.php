<?php /** Needs: $report */ ?>
<div class="modal-backdrop" id="modal-notfound" hidden>
    <div class="modal" role="dialog" aria-modal="true" aria-labelledby="nf-title">
        <h2 id="nf-title" class="modal-title">Not found</h2>
        <label class="field">
            <span class="field-label">Report notes</span>
            <textarea id="notFoundNotes" rows="4" placeholder="Where did you look? What did you find?"><?= h($report['notes']) ?></textarea>
        </label>
        <div class="modal-actions">
            <button type="button" class="btn btn-primary btn-block" id="saveNotFound">Save</button>
            <button type="button" class="btn btn-ghost btn-block" data-close-modal>Cancel</button>
        </div>
    </div>
</div>

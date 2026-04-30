/* ========================================================
   app.js — Fonctionnalités JavaScript Cabinet Médical
   ======================================================== */

document.addEventListener('DOMContentLoaded', function () {

    // --------------------------------------------------------
    // 1. Ajout dynamique de lignes médicaments dans ordonnance
    // --------------------------------------------------------
    const btnAjouter = document.getElementById('btn-ajouter-ligne');
    const container  = document.getElementById('lignes-container');

    if (btnAjouter && container) {
        btnAjouter.addEventListener('click', function () {
            const index = container.querySelectorAll('.ligne-medicament').length;

            const div = document.createElement('div');
            div.className = 'ligne-medicament border rounded p-3 mb-2 bg-light';
            div.innerHTML = `
                <div class="row g-2 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Médicament <span class="text-danger">*</span></label>
                        <input type="text" class="form-control form-control-sm"
                               name="medicaments[${index}].nomMedicament"
                               placeholder="Ex: Paracétamol 500mg" required/>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Posologie <span class="text-danger">*</span></label>
                        <input type="text" class="form-control form-control-sm"
                               name="medicaments[${index}].posologie"
                               placeholder="Ex: 1 comprimé 3x/jour" required/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Durée</label>
                        <input type="text" class="form-control form-control-sm"
                               name="medicaments[${index}].duree"
                               placeholder="Ex: 7 jours"/>
                    </div>
                    <div class="col-md-1 text-end">
                        <button type="button" class="btn btn-sm btn-outline-danger btn-supprimer-ligne">
                            <i class="bi bi-trash"></i>
                        </button>
                    </div>
                </div>`;
            container.appendChild(div);
            attachSupprimerListeners();
        });
    }

    // Supprimer une ligne
    function attachSupprimerListeners() {
        document.querySelectorAll('.btn-supprimer-ligne').forEach(function (btn) {
            btn.onclick = function () {
                btn.closest('.ligne-medicament').remove();
                reindexerLignes();
            };
        });
    }

    // Réindexer les noms de champs après suppression
    function reindexerLignes() {
        container.querySelectorAll('.ligne-medicament').forEach(function (ligne, idx) {
            ligne.querySelectorAll('input').forEach(function (input) {
                input.name = input.name.replace(/\[\d+\]/, `[${idx}]`);
            });
        });
    }

    // Attacher les listeners au chargement
    attachSupprimerListeners();

    // --------------------------------------------------------
    // 2. Auto-fermeture des alertes flash après 4 secondes
    // --------------------------------------------------------
    document.querySelectorAll('.alert.alert-success, .alert.alert-danger').forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            if (bsAlert) bsAlert.close();
        }, 4000);
    });
});


/**
 * Student Management System — Main JavaScript
 * Handles sidebar toggle, alerts, and UI enhancements
 */

document.addEventListener('DOMContentLoaded', function () {

    // =============================================
    // Sidebar Toggle
    // =============================================
    const sidebar       = document.getElementById('sidebar');
    const sidebarToggle = document.getElementById('sidebarToggle');

    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener('click', function () {
            sidebar.classList.toggle('open');

            // On desktop: collapse/expand by adjusting margin
            if (window.innerWidth > 768) {
                const mainWrapper = document.querySelector('.main-wrapper');
                if (mainWrapper) {
                    if (sidebar.classList.contains('collapsed')) {
                        sidebar.classList.remove('collapsed');
                        mainWrapper.style.marginLeft = '260px';
                    } else {
                        sidebar.classList.add('collapsed');
                        mainWrapper.style.marginLeft = '0px';
                        sidebar.style.transform = 'translateX(-100%)';
                    }
                }
            }
        });
    }

    // =============================================
    // Auto-dismiss alerts after 5 seconds
    // =============================================
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            if (bsAlert) bsAlert.close();
        }, 5000);
    });

    // =============================================
    // Phone number input: digits only
    // =============================================
    const phoneInputs = document.querySelectorAll('input[type="tel"]');
    phoneInputs.forEach(function (input) {
        input.addEventListener('input', function () {
            this.value = this.value.replace(/[^0-9]/g, '');
        });
    });

    // =============================================
    // Number input: marks range validation live preview
    // =============================================
    const marksInput = document.getElementById('marksObtained');
    const totalInput = document.getElementById('totalMarks');

    if (marksInput && totalInput) {
        function updatePercentage() {
            const obtained = parseInt(marksInput.value) || 0;
            const total    = parseInt(totalInput.value)  || 100;
            const pct      = total > 0 ? ((obtained / total) * 100).toFixed(1) : 0;

            let preview = document.getElementById('marksPreview');
            if (!preview) {
                preview = document.createElement('small');
                preview.id = 'marksPreview';
                preview.className = 'text-muted d-block mt-1';
                marksInput.parentNode.appendChild(preview);
            }
            preview.textContent = `Percentage: ${pct}%`;
        }

        marksInput.addEventListener('input', updatePercentage);
        totalInput.addEventListener('input', updatePercentage);
    }

    // =============================================
    // Confirm delete buttons
    // =============================================
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('click', function (e) {
            if (!confirm(el.getAttribute('data-confirm'))) {
                e.preventDefault();
            }
        });
    });

    // =============================================
    // Set today's date as default for date inputs
    // =============================================
    const today = new Date().toISOString().split('T')[0];
    document.querySelectorAll('input[type="date"]').forEach(function (input) {
        if (!input.value) {
            input.value = today;
        }
    });

    // =============================================
    // Table row click → navigate to first link in row
    // =============================================
    document.querySelectorAll('.data-table tbody tr').forEach(function (row) {
        row.style.cursor = 'default';
    });

    console.log('%c Student Management System %c v1.0.0 ',
        'background:#6366f1;color:white;font-weight:bold;padding:4px 8px;border-radius:4px 0 0 4px;',
        'background:#1e293b;color:#94a3b8;padding:4px 8px;border-radius:0 4px 4px 0;'
    );
});

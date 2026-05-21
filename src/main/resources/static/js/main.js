document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(function (el) {
        new bootstrap.Tooltip(el);
    });

    document.querySelectorAll('.flash-source').forEach(function (source) {
        showToast(source.dataset.message, source.dataset.type || 'success');
    });

    document.querySelectorAll('form').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (form.hasAttribute('data-validate') && !form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
                form.classList.add('was-validated');
                showToast('Vui lòng kiểm tra lại thông tin vừa nhập.', 'danger');
                return;
            }
            document.querySelector('.app-loader')?.classList.add('show');
        });
    });

    document.querySelectorAll('a[href]:not([href^="#"]):not([target])').forEach(function (link) {
        link.addEventListener('click', function () {
            document.querySelector('.app-loader')?.classList.add('show');
        });
    });
});

function showToast(message, type) {
    if (!message) {
        return;
    }

    const stack = document.getElementById('toastStack');
    if (!stack) {
        return;
    }

    const toast = document.createElement('div');
    toast.className = 'app-toast toast-' + type;
    toast.innerHTML = `
        <div><i class="bi ${type === 'danger' ? 'bi-exclamation-circle' : 'bi-check-circle'}"></i></div>
        <div>${escapeHtml(message)}</div>
        <button class="toast-close" type="button" aria-label="Đóng">&times;</button>
    `;

    toast.querySelector('.toast-close').addEventListener('click', function () {
        toast.remove();
    });

    stack.appendChild(toast);
    window.setTimeout(function () {
        toast.remove();
    }, 4200);
}

function escapeHtml(value) {
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

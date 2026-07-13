/* ═══════════════════════════════════════════════════════
   Sawai Associates — Core Application Logic
   Auth, API helpers, navigation, toast notifications
   ═══════════════════════════════════════════════════════ */

// ── Auth Guard ──
(function () {
    const token = localStorage.getItem('authToken');
    if (!token) {
        window.location.href = 'index.html';
        return;
    }

    // Set user info in sidebar
    const username = localStorage.getItem('username') || 'User';
    const role = localStorage.getItem('userRole') || 'AGENT';

    document.getElementById('displayUsername').textContent = username.charAt(0).toUpperCase() + username.slice(1);
    document.getElementById('displayRole').textContent = role;
    document.getElementById('userAvatar').textContent = username.charAt(0).toUpperCase();
    document.getElementById('stat-role').textContent = role;
})();

// ── API Helper ──
const API_BASE = '/api';

async function apiRequest(endpoint, method = 'GET', body = null) {
    const token = localStorage.getItem('authToken');
    const headers = {
        'Content-Type': 'application/json',
        'X-Auth-Token': token
    };

    const options = { method, headers };
    if (body) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(`${API_BASE}${endpoint}`, options);

    // Handle auth errors
    if (response.status === 401) {
        showToast('Session expired. Please login again.', 'error');
        setTimeout(() => {
            localStorage.clear();
            window.location.href = 'index.html';
        }, 1500);
        throw new Error('Unauthorized');
    }

    if (response.status === 403) {
        showToast('Access denied. ADMIN privileges required for this action.', 'warning');
        throw new Error('Forbidden');
    }

    if (response.status === 204) {
        return null; // No content (e.g., after DELETE)
    }

    const data = await response.json();

    if (!response.ok) {
        const message = data.message || data.errors
            ? Object.values(data.errors || {}).join(', ')
            : 'Something went wrong';
        throw new Error(message);
    }

    return data;
}

// ── Navigation ──
function switchModule(moduleName) {
    // Hide all modules
    document.querySelectorAll('.module-section').forEach(s => s.classList.remove('active'));

    // Deactivate all nav items
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));

    // Show target module
    const target = document.getElementById(`module-${moduleName}`);
    if (target) target.classList.add('active');

    // Activate nav item
    const navItem = document.querySelector(`.nav-item[data-module="${moduleName}"]`);
    if (navItem) navItem.classList.add('active');

    // Load data for the module
    switch (moduleName) {
        case 'dashboard':
            loadDashboardStats();
            break;
        case 'customers':
            loadCustomers();
            break;
        case 'policies':
            loadPolicies();
            break;
        case 'leads':
            loadLeads();
            break;
    }
}

// ── Logout ──
function logout() {
    localStorage.clear();
    window.location.href = 'index.html';
}

// ── Modal Helpers ──
function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
}

// Close modal on overlay click
document.querySelectorAll('.modal-overlay').forEach(overlay => {
    overlay.addEventListener('click', (e) => {
        if (e.target === overlay) {
            overlay.classList.remove('show');
        }
    });
});

// Close modal on Escape key
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
        document.querySelectorAll('.modal-overlay.show').forEach(m => m.classList.remove('show'));
    }
});

// ── Toast Notifications ──
function showToast(message, type = 'success') {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
        if (toast.parentNode) {
            toast.remove();
        }
    }, 3000);
}

// ── Dashboard Stats ──
async function loadDashboardStats() {
    try {
        const [customers, policies, leads] = await Promise.all([
            apiRequest('/customers'),
            apiRequest('/policies'),
            apiRequest('/leads')
        ]);

        document.getElementById('stat-customers').textContent = customers.length;
        document.getElementById('stat-policies').textContent = policies.length;
        document.getElementById('stat-leads').textContent = leads.length;
    } catch (error) {
        console.error('Failed to load dashboard stats:', error);
    }
}

// ── Check if user is admin ──
function isAdmin() {
    return localStorage.getItem('userRole') === 'ADMIN';
}

// ── Initialize ──
loadDashboardStats();

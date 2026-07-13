/* ═══════════════════════════════════════════════════════
   Policies Module — CRUD Operations
   ═══════════════════════════════════════════════════════ */

let policiesData = [];

async function loadPolicies() {
    try {
        policiesData = await apiRequest('/policies');
        renderPoliciesTable(policiesData);
    } catch (error) {
        console.error('Failed to load policies:', error);
    }
}

function renderPoliciesTable(policies) {
    const tbody = document.getElementById('policiesTableBody');

    if (policies.length === 0) {
        tbody.innerHTML = `
            <tr><td colspan="8">
                <div class="empty-state">
                    <div class="icon">📋</div>
                    <h3>No policies found</h3>
                    <p>Click "Add Policy" to create your first policy record</p>
                </div>
            </td></tr>`;
        return;
    }

    tbody.innerHTML = policies.map(p => `
        <tr>
            <td>${p.policyNumber}</td>
            <td>${p.policyName}</td>
            <td><span class="badge badge-new">${p.policyType || '—'}</span></td>
            <td>₹${p.premiumAmount ? Number(p.premiumAmount).toLocaleString('en-IN') : '—'}</td>
            <td>${p.coverageTerm ? p.coverageTerm + ' mo' : '—'}</td>
            <td>${p.effectiveStartDate || '—'}</td>
            <td>${p.customer ? p.customer.firstName + ' ' + p.customer.lastName : '—'}</td>
            <td>
                <div class="table-actions">
                    <button class="btn btn-secondary btn-sm" onclick="editPolicy(${p.id})" title="Edit">✏️</button>
                    ${isAdmin() ? `<button class="btn btn-danger btn-sm" onclick="deletePolicy(${p.id})" title="Delete">🗑️</button>` : ''}
                </div>
            </td>
        </tr>
    `).join('');
}

function filterPolicies() {
    const query = document.getElementById('policySearch').value.toLowerCase();
    const filtered = policiesData.filter(p =>
        `${p.policyNumber} ${p.policyName} ${p.policyType || ''} ${p.customer ? p.customer.firstName + ' ' + p.customer.lastName : ''}`.toLowerCase().includes(query)
    );
    renderPoliciesTable(filtered);
}

async function openPolicyModal(policy = null) {
    document.getElementById('policyModalTitle').textContent = policy ? 'Edit Policy' : 'Add Policy';
    document.getElementById('policyId').value = policy ? policy.id : '';
    document.getElementById('policyNumber').value = policy ? policy.policyNumber : '';
    document.getElementById('policyName').value = policy ? policy.policyName : '';
    document.getElementById('policyType').value = policy ? policy.policyType || 'LIFE' : 'LIFE';
    document.getElementById('premiumAmount').value = policy ? policy.premiumAmount : '';
    document.getElementById('coverageTerm').value = policy ? policy.coverageTerm : '';
    document.getElementById('effectiveStartDate').value = policy ? policy.effectiveStartDate || '' : '';

    // Load customers for dropdown
    try {
        const customers = await apiRequest('/customers');
        const select = document.getElementById('policyCustomerId');
        select.innerHTML = '<option value="">Select a customer...</option>' +
            customers.map(c => `<option value="${c.customerId}" ${policy && policy.customer && policy.customer.customerId === c.customerId ? 'selected' : ''}>${c.firstName} ${c.lastName} (${c.email})</option>`).join('');
    } catch (error) {
        console.error('Failed to load customers for dropdown:', error);
    }

    document.getElementById('policyModal').classList.add('show');
}

function editPolicy(id) {
    const policy = policiesData.find(p => p.id === id);
    if (policy) openPolicyModal(policy);
}

async function savePolicy(event) {
    event.preventDefault();

    const id = document.getElementById('policyId').value;
    const body = {
        policyNumber: document.getElementById('policyNumber').value.trim(),
        policyName: document.getElementById('policyName').value.trim(),
        policyType: document.getElementById('policyType').value,
        premiumAmount: document.getElementById('premiumAmount').value || null,
        coverageTerm: document.getElementById('coverageTerm').value || null,
        effectiveStartDate: document.getElementById('effectiveStartDate').value || null,
        customerId: document.getElementById('policyCustomerId').value
    };

    if (!body.customerId) {
        showToast('Please select a customer', 'error');
        return false;
    }

    try {
        if (id) {
            await apiRequest(`/policies/${id}`, 'PUT', body);
            showToast('Policy updated successfully');
        } else {
            await apiRequest('/policies', 'POST', body);
            showToast('Policy created successfully');
        }
        closeModal('policyModal');
        loadPolicies();
        loadDashboardStats();
    } catch (error) {
        showToast(error.message, 'error');
    }
    return false;
}

async function deletePolicy(id) {
    if (!confirm('Are you sure you want to delete this policy?')) return;

    try {
        await apiRequest(`/policies/${id}`, 'DELETE');
        showToast('Policy deleted successfully');
        loadPolicies();
        loadDashboardStats();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

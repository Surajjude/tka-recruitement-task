

let leadsData = [];

async function loadLeads() {
    try {
        leadsData = await apiRequest('/leads');
        renderLeadsTable(leadsData);
    } catch (error) {
        console.error('Failed to load leads:', error);
    }
}

function renderLeadsTable(leads) {
    const tbody = document.getElementById('leadsTableBody');

    if (leads.length === 0) {
        tbody.innerHTML = `
            <tr><td colspan="7">
                <div class="empty-state">
                    <div class="icon">🎯</div>
                    <h3>No leads found</h3>
                    <p>Click "Add Lead" to create your first sales prospect</p>
                </div>
            </td></tr>`;
        return;
    }

    tbody.innerHTML = leads.map(l => {
        const statusClass = getLeadStatusClass(l.leadStatus);
        return `
            <tr>
                <td>${l.leadId}</td>
                <td>${l.prospectName}</td>
                <td>${l.contactInfo || '—'}</td>
                <td>${l.referralSource || '—'}</td>
                <td><span class="badge ${statusClass}">${l.leadStatus}</span></td>
                <td>${l.assignedAgent || '—'}</td>
                <td>
                    <div class="table-actions">
                        <button class="btn btn-secondary btn-sm" onclick="editLead(${l.leadId})" title="Edit">✏️</button>
                        ${isAdmin() ? `<button class="btn btn-danger btn-sm" onclick="deleteLead(${l.leadId})" title="Delete">🗑️</button>` : ''}
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function getLeadStatusClass(status) {
    switch ((status || '').toUpperCase()) {
        case 'NEW': return 'badge-new';
        case 'CONTACTED': return 'badge-contacted';
        case 'QUALIFIED': return 'badge-qualified';
        case 'CONVERTED': return 'badge-converted';
        case 'LOST': return 'badge-lost';
        default: return 'badge-new';
    }
}

function filterLeads() {
    const query = document.getElementById('leadSearch').value.toLowerCase();
    const filtered = leadsData.filter(l =>
        `${l.prospectName} ${l.contactInfo || ''} ${l.referralSource || ''} ${l.assignedAgent || ''} ${l.leadStatus}`.toLowerCase().includes(query)
    );
    renderLeadsTable(filtered);
}

function openLeadModal(lead = null) {
    document.getElementById('leadModalTitle').textContent = lead ? 'Edit Lead' : 'Add Lead';
    document.getElementById('leadId').value = lead ? lead.leadId : '';
    document.getElementById('prospectName').value = lead ? lead.prospectName : '';
    document.getElementById('contactInfo').value = lead ? lead.contactInfo || '' : '';
    document.getElementById('referralSource').value = lead ? lead.referralSource || '' : '';
    document.getElementById('leadStatus').value = lead ? lead.leadStatus : 'NEW';
    document.getElementById('assignedAgent').value = lead ? lead.assignedAgent || '' : '';
    document.getElementById('leadModal').classList.add('show');
}

function editLead(id) {
    const lead = leadsData.find(l => l.leadId === id);
    if (lead) openLeadModal(lead);
}

async function saveLead(event) {
    event.preventDefault();

    const id = document.getElementById('leadId').value;
    const body = {
        prospectName: document.getElementById('prospectName').value.trim(),
        contactInfo: document.getElementById('contactInfo').value.trim() || null,
        referralSource: document.getElementById('referralSource').value.trim() || null,
        leadStatus: document.getElementById('leadStatus').value,
        assignedAgent: document.getElementById('assignedAgent').value.trim() || null
    };

    try {
        if (id) {
            await apiRequest(`/leads/${id}`, 'PUT', body);
            showToast('Lead updated successfully');
        } else {
            await apiRequest('/leads', 'POST', body);
            showToast('Lead created successfully');
        }
        closeModal('leadModal');
        loadLeads();
        loadDashboardStats();
    } catch (error) {
        showToast(error.message, 'error');
    }
    return false;
}

async function deleteLead(id) {
    if (!confirm('Are you sure you want to delete this lead?')) return;

    try {
        await apiRequest(`/leads/${id}`, 'DELETE');
        showToast('Lead deleted successfully');
        loadLeads();
        loadDashboardStats();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

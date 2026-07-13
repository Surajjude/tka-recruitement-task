/* ═══════════════════════════════════════════════════════
   Customers Module — CRUD Operations
   ═══════════════════════════════════════════════════════ */

let customersData = [];

async function loadCustomers() {
    try {
        customersData = await apiRequest('/customers');
        renderCustomersTable(customersData);
    } catch (error) {
        console.error('Failed to load customers:', error);
    }
}

function renderCustomersTable(customers) {
    const tbody = document.getElementById('customersTableBody');

    if (customers.length === 0) {
        tbody.innerHTML = `
            <tr><td colspan="7">
                <div class="empty-state">
                    <div class="icon">👥</div>
                    <h3>No customers found</h3>
                    <p>Click "Add Customer" to create your first customer record</p>
                </div>
            </td></tr>`;
        return;
    }

    tbody.innerHTML = customers.map(c => `
        <tr>
            <td>${c.customerId}</td>
            <td>${c.firstName} ${c.lastName}</td>
            <td>${c.email}</td>
            <td>${c.phoneNumber || '—'}</td>
            <td>${c.dateOfBirth || '—'}</td>
            <td><span class="badge badge-${c.accountStatus === 'ACTIVE' ? 'active' : 'inactive'}">${c.accountStatus}</span></td>
            <td>
                <div class="table-actions">
                    <button class="btn btn-secondary btn-sm" onclick="editCustomer(${c.customerId})" title="Edit">✏️</button>
                    ${isAdmin() ? `<button class="btn btn-danger btn-sm" onclick="deleteCustomer(${c.customerId})" title="Delete">🗑️</button>` : ''}
                </div>
            </td>
        </tr>
    `).join('');
}

function filterCustomers() {
    const query = document.getElementById('customerSearch').value.toLowerCase();
    const filtered = customersData.filter(c =>
        `${c.firstName} ${c.lastName} ${c.email} ${c.phoneNumber || ''}`.toLowerCase().includes(query)
    );
    renderCustomersTable(filtered);
}

function openCustomerModal(customer = null) {
    document.getElementById('customerModalTitle').textContent = customer ? 'Edit Customer' : 'Add Customer';
    document.getElementById('customerId').value = customer ? customer.customerId : '';
    document.getElementById('firstName').value = customer ? customer.firstName : '';
    document.getElementById('lastName').value = customer ? customer.lastName : '';
    document.getElementById('customerEmail').value = customer ? customer.email : '';
    document.getElementById('phoneNumber').value = customer ? customer.phoneNumber || '' : '';
    document.getElementById('dateOfBirth').value = customer ? customer.dateOfBirth || '' : '';
    document.getElementById('accountStatus').value = customer ? customer.accountStatus : 'ACTIVE';
    document.getElementById('customerModal').classList.add('show');
}

function editCustomer(id) {
    const customer = customersData.find(c => c.customerId === id);
    if (customer) openCustomerModal(customer);
}

async function saveCustomer(event) {
    event.preventDefault();

    const id = document.getElementById('customerId').value;
    const body = {
        firstName: document.getElementById('firstName').value.trim(),
        lastName: document.getElementById('lastName').value.trim(),
        email: document.getElementById('customerEmail').value.trim(),
        phoneNumber: document.getElementById('phoneNumber').value.trim() || null,
        dateOfBirth: document.getElementById('dateOfBirth').value || null,
        accountStatus: document.getElementById('accountStatus').value
    };

    try {
        if (id) {
            await apiRequest(`/customers/${id}`, 'PUT', body);
            showToast('Customer updated successfully');
        } else {
            await apiRequest('/customers', 'POST', body);
            showToast('Customer created successfully');
        }
        closeModal('customerModal');
        loadCustomers();
        loadDashboardStats();
    } catch (error) {
        showToast(error.message, 'error');
    }
    return false;
}

async function deleteCustomer(id) {
    if (!confirm('Are you sure you want to delete this customer? This action cannot be undone.')) return;

    try {
        await apiRequest(`/customers/${id}`, 'DELETE');
        showToast('Customer deleted successfully');
        loadCustomers();
        loadDashboardStats();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

/** Admin dashboard logic: lists all applications with admin actions. */
document.addEventListener('DOMContentLoaded', async () => {
  renderNavbar();
  if (!requireSession('admin')) return;

  const admin = getSession('admin');
  document.getElementById('welcomeText').textContent = 'Managing as ' + admin.name;

  await loadApplications(admin.adminId);
});

async function loadApplications(adminId) {
  const tbody = document.getElementById('applicationsBody');
  const empty = document.getElementById('applicationsEmpty');
  tbody.innerHTML = '';

  let rows = [];
  try {
    rows = await apiGet('/admin/applications');
  } catch (err) {
    showAlert(err.message, 'error');
    return;
  }

  if (!rows || rows.length === 0) {
    empty.hidden = false;
    return;
  }
  empty.hidden = true;

  rows.forEach((row) => {
    const a = row.application;
    const tr = document.createElement('tr');
    tr.innerHTML =
      '<td>#' + a.applicationId + '</td>' +
      '<td>' + escapeHtml(a.studentName) + '<br><small class="muted">' + escapeHtml(a.department) + '</small></td>' +
      '<td>' + escapeHtml(a.scholarshipName) + '<br><small class="muted">' + escapeHtml(a.scholarshipType) + '</small></td>' +
      '<td>' + Number(a.cgpa).toFixed(2) + '</td>' +
      '<td>' + formatMoney(a.income) + '</td>' +
      '<td>' + (a.eligible
        ? '<span class="badge badge-eligible">Eligible</span>'
        : '<span class="badge badge-not-eligible">Not Eligible</span>') + '</td>' +
      '<td>' + formatMoney(a.calculatedAmount) + '</td>' +
      '<td>' + statusBadge(a.status) + '</td>' +
      '<td>' +
        '<div class="btn-group">' +
          '<a class="btn btn-outline btn-sm" href="verification.html?applicationId=' + a.applicationId + '">Verify</a>' +
          (a.status === 'PENDING' || a.status === 'UNDER_VERIFICATION'
            ? '<button class="btn btn-sm btn-green" onclick="decide(' + a.applicationId + ',' + adminId + ',\'APPROVE\')">Approve</button>' +
              '<button class="btn btn-sm btn-red" onclick="decide(' + a.applicationId + ',' + adminId + ',\'REJECT\')">Reject</button>'
            : '') +
        '</div>' +
      '</td>';
    tbody.appendChild(tr);
  });
}

async function decide(applicationId, adminId, action) {
  hideAlert();
  if (!window.confirm('Are you sure you want to ' + action.toLowerCase() + ' application #' + applicationId + '?')) return;
  try {
    await apiFetch('/admin/applications/' + applicationId + '/status?adminId=' + adminId + '&action=' + action, {
      method: 'POST'
    });
    await loadApplications(adminId);
  } catch (err) {
    showAlert(err.message, 'error');
  }
}
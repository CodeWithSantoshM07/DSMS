/** Verification view (admin): shows a single application + its documents and
 *  lets the admin mark the documents VERIFIED or REJECTED with a remark. */
document.addEventListener('DOMContentLoaded', async () => {
  renderNavbar();
  if (!requireSession('admin')) return;

  const admin = getSession('admin');
  const applicationId = new URLSearchParams(window.location.search).get('applicationId');
  if (!applicationId) {
    showAlert('No application selected.', 'error');
    return;
  }

  // Load the application row (included documents) from the admin list.
  let rows = [];
  try {
    rows = await apiGet('/admin/applications');
  } catch (err) {
    showAlert(err.message, 'error');
    return;
  }

  const row = rows.find((r) => String(r.application.applicationId) === String(applicationId));
  if (!row) {
    showAlert('Application not found.', 'error');
    return;
  }
  renderApplication(row);

  const form = document.getElementById('verifyForm');
  const submitBtn = document.getElementById('submitBtn');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    hideAlert();

    const decision = document.getElementById('decision').value;
    const remark = document.getElementById('remark').value.trim();

    if (!decision) {
      showAlert('Please choose a verification decision.', 'error');
      return;
    }

    setLoading(submitBtn, true, 'Submitting...');
    try {
      await apiPostJson('/admin/applications/' + applicationId + '/verify?adminId=' + admin.adminId, {
        decision: decision,
        remark: remark
      });
      showAlert('Verification updated successfully.', 'success');
      setTimeout(() => { window.location.href = 'admin-dashboard.html'; }, 900);
    } catch (err) {
      showAlert(err.message, 'error');
    } finally {
      setLoading(submitBtn, false);
    }
  });
});

function renderApplication(row) {
  const a = row.application;
  document.getElementById('appStatusBadge').innerHTML = statusBadge(a.status);

  document.getElementById('appDetails').innerHTML =
    '<div class="pv"><label>Student</label><div class="val">' + escapeHtml(a.studentName) + '</div></div>' +
    '<div class="pv"><label>Scholarship</label><div class="val">' + escapeHtml(a.scholarshipName) + '</div></div>' +
    '<div class="pv"><label>CGPA</label><div class="val">' + Number(a.cgpa).toFixed(2) + '</div></div>' +
    '<div class="pv"><label>Income</label><div class="val">' + formatMoney(a.income) + '</div></div>' +
    '<div class="pv"><label>Eligibility</label><div class="val">' + (a.eligible ? 'Eligible' : 'Not Eligible') + '</div></div>' +
    '<div class="pv"><label>Calculated Amount</label><div class="val">' + formatMoney(a.calculatedAmount) + '</div></div>' +
    '<div class="pv"><label>Verification Status</label><div class="val">' + statusBadge(a.verificationStatus) + '</div></div>';

  // Documents with download links.
  const docs = row.documents || [];
  const list = document.getElementById('documentsList');
  if (docs.length === 0) {
    list.innerHTML = '<li class="muted">No documents were uploaded with this application.</li>';
  } else {
    list.innerHTML = docs.map((d) =>
      '<li><a href="' + API_BASE + '/files/' + encodeURIComponent(d) + '" target="_blank" rel="noopener">' +
      escapeHtml(d) + ' &#8595;</a></li>'
    ).join('');
  }
}
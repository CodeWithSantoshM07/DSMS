/** Student dashboard logic: loads profile, applications and scholarships. */
document.addEventListener('DOMContentLoaded', async () => {
  renderNavbar();
  if (!requireSession('student')) return;

  const session = getSession('student');

  try {
    const [profile, apps, list] = await Promise.all([
      loadProfile(session.studentId),
      loadApplications(session.studentId),
      apiGet('/scholarships?studentId=' + session.studentId)
    ]);
    renderScholarships(list, apps);
  } catch (err) {
    showAlert(err.message, 'error');
  }
});

async function loadProfile(studentId) {
  const p = await apiGet('/students/' + studentId + '/profile');
  document.getElementById('welcomeText').textContent = 'Welcome, ' + p.name + '!';
  document.getElementById('pName').textContent = p.name;
  document.getElementById('pEmail').textContent = p.email;
  document.getElementById('pDept').textContent = p.department;
  document.getElementById('pCgpa').textContent = Number(p.cgpa).toFixed(2);
  document.getElementById('pIncome').textContent = formatMoney(p.income);
  return p;
}

async function loadApplications(studentId) {
  const apps = await apiGet('/applications?studentId=' + studentId);
  const tbody = document.getElementById('applicationsBody');
  const empty = document.getElementById('applicationsEmpty');
  tbody.innerHTML = '';

  if (!apps || apps.length === 0) {
    empty.hidden = false;
    return [];
  }
  empty.hidden = true;

  apps.forEach((a) => {
    const tr = document.createElement('tr');
    tr.innerHTML =
      '<td>' + escapeHtml(a.scholarshipName) + '</td>' +
      '<td><span class="type-tag">' + escapeHtml(a.scholarshipType) + '</span></td>' +
      '<td>' + formatMoney(a.calculatedAmount) + '</td>' +
      '<td>' + (a.eligible
        ? '<span class="badge badge-eligible">Eligible</span>'
        : '<span class="badge badge-not-eligible">Not Eligible</span>') + '</td>' +
      '<td>' + statusBadge(a.status) + '</td>' +
      '<td>' + escapeHtml(a.appliedAt ? new Date(a.appliedAt).toLocaleDateString() : '') + '</td>';
    tbody.appendChild(tr);
  });
  return apps;
}

function renderScholarships(list, apps) {
  const container = document.getElementById('scholarshipsList');
  const empty = document.getElementById('scholarshipsEmpty');
  container.innerHTML = '';

  if (!list || list.length === 0) {
    empty.hidden = false;
    return;
  }
  empty.hidden = true;

  // Map existing applications by scholarshipId
  const appliedMap = {};
  if (apps && Array.isArray(apps)) {
    apps.forEach((a) => {
      if (a.scholarshipId) {
        appliedMap[a.scholarshipId] = a.status;
      }
    });
  }

  list.forEach((s) => {
    const existingStatus = appliedMap[s.scholarshipId];
    const card = document.createElement('div');
    card.className = 'col';

    let actionHtml = '';
    let statusLabelHtml = '';

    if (existingStatus) {
      statusLabelHtml = statusBadge(existingStatus);
      actionHtml = '<span class="text-muted" style="font-size:0.85rem;">Already Applied</span>';
    } else if (s.eligible) {
      statusLabelHtml = '<span class="badge badge-eligible">Eligible</span>';
      actionHtml = '<a class="btn btn-primary btn-sm" href="apply.html?scholarshipId=' + s.scholarshipId + '">Apply for Scholarship</a>';
    } else {
      statusLabelHtml = '<span class="badge badge-not-eligible">Not Eligible</span>';
      actionHtml = '<span class="text-muted" style="font-size:0.85rem;">Criteria Not Met</span>';
    }

    card.innerHTML =
      '<div class="scholarship-card">' +
        '<div>' +
          '<div class="flex-between mb-1">' +
            '<span class="type-tag">' + escapeHtml(s.type) + ' Scholarship</span>' +
            statusLabelHtml +
          '</div>' +
          '<h3 style="margin-top:4px;">' + escapeHtml(s.name) + '</h3>' +
        '</div>' +
        '<p class="desc"><strong>Description / Remarks:</strong> ' + escapeHtml(s.description) + '</p>' +
        '<div class="meta" style="margin-bottom:8px;">' +
          '<span><strong>Minimum CGPA:</strong> ' + Number(s.minCgpa).toFixed(2) + '</span>' +
          '<span><strong>Max Family Income:</strong> ' + formatMoney(s.maxIncome) + '</span>' +
        '</div>' +
        '<div class="meta" style="font-size:0.82rem; color:#555; background:rgba(0,0,0,0.03); padding:6px 10px; border-radius:4px; margin-bottom:12px;">' +
          '<strong>Eligibility Criteria:</strong> CGPA &ge; ' + Number(s.minCgpa).toFixed(2) + ' and Household Income &le; ' + formatMoney(s.maxIncome) +
        '</div>' +
        '<div class="flex-between align-center" style="margin-top:auto;">' +
          '<div>' +
            '<small class="muted" style="display:block;font-size:0.75rem;">Scholarship Amount</small>' +
            '<div class="amount" style="font-size:1.15rem;font-weight:700;">' + formatMoney(s.calculatedAmount || s.baseAmount) + '</div>' +
          '</div>' +
          actionHtml +
        '</div>' +
      '</div>';
    container.appendChild(card);
  });
}
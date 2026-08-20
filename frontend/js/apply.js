/** Scholarship application form logic (with document upload + eligibility preview). */
document.addEventListener('DOMContentLoaded', async () => {
  renderNavbar();
  if (!requireSession('student')) return;

  const session = getSession('student');
  const studentId = session.studentId;
  const preselectId = new URLSearchParams(window.location.search).get('scholarshipId');
  const select = document.getElementById('scholarshipSelect');
  const eligibilityCard = document.getElementById('eligibilityCard');

  const nameInput = document.getElementById('studentName');
  if (nameInput) {
    if (session && session.name) {
      nameInput.value = session.name;
    }
    // Fetch full profile to ensure latest name
    apiGet('/students/' + studentId + '/profile')
      .then((p) => { if (p && p.name) nameInput.value = p.name; })
      .catch(() => {});
  }

  // Load scholarships to populate the dropdown + show eligibility preview.
  let scholarships = [];
  try {
    scholarships = await apiGet('/scholarships?studentId=' + studentId);
    select.innerHTML = '';
    scholarships.forEach((s) => {
      const opt = document.createElement('option');
      opt.value = s.scholarshipId;
      opt.textContent = s.name + '  (' + s.type + ' - ' + formatMoney(s.calculatedAmount) + ')';
      if (preselectId && String(s.scholarshipId) === String(preselectId)) opt.selected = true;
      select.appendChild(opt);
    });
    renderEligibility(scholarships.find((s) => String(s.scholarshipId) === String(select.value)));
  } catch (err) {
    showAlert(err.message, 'error');
    return;
  }

  select.addEventListener('change', () => {
    renderEligibility(scholarships.find((s) => String(s.scholarshipId) === String(select.value)));
  });

  function renderEligibility(s) {
    if (!s) {
      eligibilityCard.textContent = '';
      return;
    }
    document.getElementById('applySubtitle').textContent = 'Submitting for: ' + s.name;
    const badge = s.eligible
      ? '<span class="badge badge-eligible">Eligible</span>'
      : '<span class="badge badge-not-eligible">Not Eligible</span>';
    eligibilityCard.innerHTML =
      '<div class="flex-between"><strong>' + escapeHtml(s.name) + '</strong>' + badge + '</div>' +
      '<p class="muted mt-0"><strong>Description:</strong> ' + escapeHtml(s.description) + '</p>' +
      '<div class="meta" style="display:flex;gap:12px;flex-wrap:wrap;font-size:.85rem;">' +
        '<span>Your estimated amount: <b>' + formatMoney(s.calculatedAmount) + '</b></span>' +
        '<span>Min CGPA: ' + Number(s.minCgpa).toFixed(2) + '</span>' +
        '<span>Max Income: ' + formatMoney(s.maxIncome) + '</span>' +
      '</div>' +
      (s.eligible ? '' : '<div class="alert alert-error show mt-2" style="display:block;">Based on your CGPA and income you do not currently meet this scholarship\'s criteria. You can still apply, but the application will be flagged accordingly.</div>');
  }

  const form = document.getElementById('applyForm');
  const submitBtn = document.getElementById('submitBtn');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    hideAlert();

    const studentName = nameInput ? nameInput.value.trim() : '';
    const scholarshipId = select.value;
    const incomeFile = document.getElementById('incomeDoc').files[0];
    const markFile = document.getElementById('markDoc').files[0];

    if (!studentName) {
      showAlert('Please enter or confirm your full name.', 'error');
      return;
    }
    if (!scholarshipId) {
      showAlert('Please choose a scholarship.', 'error');
      return;
    }
    if (!incomeFile && !markFile) {
      showAlert('Please attach at least one supporting document (income certificate or mark sheet).', 'error');
      return;
    }

    const fd = new FormData();
    fd.append('studentId', studentId);
    fd.append('scholarshipId', scholarshipId);
    fd.append('studentName', studentName);
    if (incomeFile) fd.append('files', incomeFile, incomeFile.name);
    if (markFile) fd.append('files', markFile, markFile.name);

    setLoading(submitBtn, true, 'Submitting...');
    try {
      await apiPostForm('/applications', fd);
      window.location.href = 'student-dashboard.html';
    } catch (err) {
      showAlert(err.message, 'error');
    } finally {
      setLoading(submitBtn, false);
    }
  });
});
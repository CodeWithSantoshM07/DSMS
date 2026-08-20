/** Reports page logic: loads aggregated statistics and renders charts. */
document.addEventListener('DOMContentLoaded', async () => {
  renderNavbar();
  if (!requireSession('admin')) return;

  const admin = getSession('admin');

  let data;
  try {
    data = await apiGet('/admin/reports?adminId=' + admin.adminId);
  } catch (err) {
    showAlert(err.message, 'error');
    return;
  }

  renderStats(data);
  renderStatusChart(data);
  renderAmountChart(data);
});

function renderStats(data) {
  const row = document.getElementById('statsRow');
  row.innerHTML =
    '<div class="stat-card"><div class="stat-value">' + data.totalApplications + '</div><div class="stat-label">Total Applications</div></div>' +
    '<div class="stat-card"><div class="stat-value" style="color:var(--green)">' + data.approvedCount + '</div><div class="stat-label">Approved</div></div>' +
    '<div class="stat-card"><div class="stat-value" style="color:var(--red)">' + data.rejectedCount + '</div><div class="stat-label">Rejected</div></div>' +
    '<div class="stat-card"><div class="stat-value" style="color:var(--amber)">' + data.pendingCount + '</div><div class="stat-label">Pending</div></div>' +
    '<div class="stat-card"><div class="stat-value">' + data.underVerificationCount + '</div><div class="stat-label">Under Verification</div></div>' +
    '<div class="stat-card"><div class="stat-value" style="color:var(--navy)">' + formatMoney(data.totalAmountAllocated) + '</div><div class="stat-label">Total Allocated</div></div>';
}

function renderStatusChart(data) {
  const ctx = document.getElementById('statusChart').getContext('2d');
  new Chart(ctx, {
    type: 'doughnut',
    data: {
      labels: ['Approved', 'Pending', 'Under Verification', 'Rejected'],
      datasets: [{
        data: [data.approvedCount, data.pendingCount, data.underVerificationCount, data.rejectedCount],
        backgroundColor: ['#1f9d55', '#b7791f', '#0D3B66', '#c53030']
      }]
    },
    options: {
      responsive: true,
      plugins: { legend: { position: 'bottom' } }
    }
  });
}

function renderAmountChart(data) {
  const ctx = document.getElementById('amountChart').getContext('2d');
  new Chart(ctx, {
    type: 'bar',
    data: {
      labels: ['Total Applications', 'Approved', 'Rejected'],
      datasets: [{
        label: 'Count',
        data: [data.totalApplications, data.approvedCount, data.rejectedCount],
        backgroundColor: ['#0D3B66', '#1f9d55', '#c53030'],
        borderRadius: 8
      }]
    },
    options: {
      responsive: true,
      plugins: { legend: { display: false } },
      scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
    }
  });
}
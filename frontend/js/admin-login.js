/** Admin login page logic. */
document.addEventListener('DOMContentLoaded', () => {
  renderNavbar();

  if (isLoggedIn('admin')) {
    window.location.href = 'admin-dashboard.html';
    return;
  }

  const form = document.getElementById('loginForm');
  const submitBtn = document.getElementById('submitBtn');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    hideAlert();

    if (!form.checkValidity()) {
      showAlert('Please fill in all fields correctly.', 'error');
      form.reportValidity();
      return;
    }

    setLoading(submitBtn, true);
    try {
      const data = await apiPostJson('/admin/login', {
        email: document.getElementById('email').value.trim(),
        password: document.getElementById('password').value
      });
      setSession('admin', data);
      window.location.href = 'admin-dashboard.html';
    } catch (err) {
      showAlert(err.message, 'error');
    } finally {
      setLoading(submitBtn, false);
    }
  });
});
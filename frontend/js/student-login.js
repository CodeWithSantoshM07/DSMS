/** Student login page logic. */
document.addEventListener('DOMContentLoaded', () => {
  renderNavbar();

  // Already logged in? Go straight to the dashboard.
  if (isLoggedIn('student')) {
    window.location.href = 'student-dashboard.html';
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
      const data = await apiPostJson('/students/login', {
        email: document.getElementById('email').value.trim(),
        password: document.getElementById('password').value
      });
      setSession('student', data);
      window.location.href = 'student-dashboard.html';
    } catch (err) {
      showAlert(err.message, 'error');
    } finally {
      setLoading(submitBtn, false);
    }
  });
});
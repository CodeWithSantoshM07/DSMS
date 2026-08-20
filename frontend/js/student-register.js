/** Student registration page logic (with frontend validation + loading state). */
document.addEventListener('DOMContentLoaded', () => {
  renderNavbar();

  if (isLoggedIn('student')) {
    window.location.href = 'student-dashboard.html';
    return;
  }

  const form = document.getElementById('registerForm');
  const submitBtn = document.getElementById('submitBtn');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    hideAlert();

    const cgpa = parseFloat(document.getElementById('cgpa').value);
    const income = parseFloat(document.getElementById('income').value);
    const password = document.getElementById('password').value;

    if (!form.checkValidity()) {
      showAlert('Please correct the highlighted fields.', 'error');
      form.reportValidity();
      return;
    }
    if (cgpa < 0 || cgpa > 10) {
      showAlert('CGPA must be between 0 and 10.', 'error');
      return;
    }
    if (income < 0) {
      showAlert('Income cannot be negative.', 'error');
      return;
    }
    if (password.length < 6) {
      showAlert('Password must be at least 6 characters.', 'error');
      return;
    }

    setLoading(submitBtn, true, 'Creating account...');
    try {
      const data = await apiPostJson('/students/register', {
        name: document.getElementById('name').value.trim(),
        email: document.getElementById('email').value.trim(),
        password: password,
        department: document.getElementById('department').value.trim(),
        cgpa: cgpa,
        income: income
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
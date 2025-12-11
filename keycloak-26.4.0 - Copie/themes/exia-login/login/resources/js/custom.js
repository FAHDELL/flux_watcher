// particles + interactions used across theme
document.addEventListener('DOMContentLoaded', function() {
  // Create floating particles if container exists
  const particlesContainers = document.querySelectorAll('.particles');
  particlesContainers.forEach(container => {
    for (let i = 0; i < 30; i++) {
      const particle = document.createElement('div');
      particle.className = 'particle';
      particle.style.left = Math.random() * 100 + '%';
      particle.style.top = Math.random() * 100 + '%';
      particle.style.animationDelay = Math.random() * 15 + 's';
      particle.style.animationDuration = (Math.random() * 10 + 10) + 's';
      container.appendChild(particle);
    }
  });

  // Password toggle
  document.querySelectorAll('.password-toggle').forEach(t => {
    t.addEventListener('click', () => {
      const input = t.previousElementSibling;
      if (!input) return;
      const type = input.type === 'password' ? 'text' : 'password';
      input.type = type;
      t.textContent = type === 'password' ? '👁️' : '🙈';
    });
  });

  // Simple form client-side validation for UX (Keycloak still validates server-side)
  document.querySelectorAll('form').forEach(f => {
    f.addEventListener('submit', function(e) {
      const firstRequired = f.querySelector('input[required]');
      if (firstRequired && !firstRequired.value) {
        e.preventDefault();
        firstRequired.focus();
        return false;
      }
    });
  });
});

// Placeholder for Google sign-in integration
function onGoogleSignIn() {
  alert('Google Sign-In integration placeholder. Implement with your IdP.');
}

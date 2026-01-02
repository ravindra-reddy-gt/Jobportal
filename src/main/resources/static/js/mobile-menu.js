// Mobile Menu Toggle
document.addEventListener('DOMContentLoaded', function() {
  const mobileMenuToggle = document.querySelector('.mobile-menu-toggle');
  const navbarNav = document.querySelector('.navbar-nav');
  
  if (mobileMenuToggle && navbarNav) {
    mobileMenuToggle.addEventListener('click', function(e) {
      e.stopPropagation();
      navbarNav.classList.toggle('active');
      const icon = mobileMenuToggle.querySelector('i');
      if (icon) {
        if (navbarNav.classList.contains('active')) {
          icon.classList.remove('bi-list');
          icon.classList.add('bi-x-lg');
        } else {
          icon.classList.remove('bi-x-lg');
          icon.classList.add('bi-list');
        }
      }
    });
    
    // Close menu when clicking outside
    document.addEventListener('click', function(e) {
      if (!navbarNav.contains(e.target) && !mobileMenuToggle.contains(e.target)) {
        navbarNav.classList.remove('active');
        const icon = mobileMenuToggle.querySelector('i');
        if (icon) {
          icon.classList.remove('bi-x-lg');
          icon.classList.add('bi-list');
        }
      }
    });
    
    // Close menu when clicking on a nav link
    const navLinks = navbarNav.querySelectorAll('.nav-link');
    navLinks.forEach(function(link) {
      link.addEventListener('click', function() {
        navbarNav.classList.remove('active');
        const icon = mobileMenuToggle.querySelector('i');
        if (icon) {
          icon.classList.remove('bi-x-lg');
          icon.classList.add('bi-list');
        }
      });
    });
  }
});

// Prevent zoom on input focus (iOS)
document.addEventListener('DOMContentLoaded', function() {
  const inputs = document.querySelectorAll('input[type="text"], input[type="email"], input[type="password"], input[type="number"], textarea, select');
  inputs.forEach(function(input) {
    if (input.style.fontSize === '' || parseInt(input.style.fontSize) < 16) {
      input.style.fontSize = '16px';
    }
  });
});


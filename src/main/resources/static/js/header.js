document.addEventListener('DOMContentLoaded', function() {
  const navIcons = document.querySelector('.nav-icons');
  if (!navIcons) return;

  // Inject styles for user menu
  const style = document.createElement('style');
  style.innerHTML = `
  .header-user-menu {
    position: absolute;
    top: 60px;
    right: 0;
    background:#fff;
    border-radius:8px;
    box-shadow:0 6px 18px rgba(0,0,0,0.12);
    min-width:180px;
    z-index:2000;
    display:none;
    overflow:hidden;
  }
  .header-user-menu.open { display:block; }
  .header-user-menu a, .header-user-menu button { display:block; padding:10px 14px; text-decoration:none; color:#333; background:transparent; border:none; width:100%; text-align:left; cursor:pointer; font-size:14px; }
  .header-user-menu a:hover, .header-user-menu button:hover { background:#f8f8f8; }
  .header-user-menu a.hidden, .header-user-menu button.hidden { display:none; }
  `;
  document.head.appendChild(style);

  // Check if user is authenticated by looking for logout form
  const logoutForm = document.querySelector('form[action="/logout"]');
  const isAuthenticated = !!logoutForm;

  // Get user role from body data attribute
  const userRole = document.body.getAttribute('data-user-role') || 'ANONYMOUS';
  const isCliente = userRole.includes('Cliente');

  // Create user menu
  const userMenu = document.createElement('div');
  userMenu.className = 'header-user-menu';
  
  // Build menu items based on auth state
  let menuHTML = '';
  
  if (isAuthenticated) {
    // Logged in user - Only show Mi Cuenta for clientes
    if (isCliente) {
      menuHTML = `
        <a href="/perfil">Mi Cuenta</a>
        <button class="logout-action" type="button">Cerrar sesión</button>
      `;
    } else {
      // Admin/Asesor - No Mi Cuenta option
      menuHTML = `
        <button class="logout-action" type="button">Cerrar sesión</button>
      `;
    }
  } else {
    // Anonymous user - all options lead to login
    menuHTML = `
      <a href="/login">Mi Cuenta</a>
      <a href="/login">Mis Pedidos</a>
      <a href="/login">Iniciar Sesión</a>
    `;
  }
  
  userMenu.innerHTML = menuHTML;
  
  // Append to navIcons parent so it positions correctly
  navIcons.style.position = 'relative';
  navIcons.appendChild(userMenu);

  // Find the user icon
  const userIcon = navIcons.querySelector('.fa-user');

  // Open/close helpers
  function openUserMenu() { userMenu.classList.add('open'); }
  function closeUserMenu() { userMenu.classList.remove('open'); }
  function toggleUserMenu() { if (userMenu.classList.contains('open')) closeUserMenu(); else openUserMenu(); }

  // Attach events
  if (userIcon) {
    userIcon.style.cursor = 'pointer';
    userIcon.addEventListener('click', function(e) {
      e.stopPropagation();
      toggleUserMenu();
    });
  }

  // Close on click outside
  document.addEventListener('click', function(e) {
    if (!userMenu.contains(e.target) && !navIcons.contains(e.target)) closeUserMenu();
  });

  // Close on ESC
  document.addEventListener('keydown', function(e) {
    if (e.key === 'Escape') {
      closeUserMenu();
    }
  });

  // Logout button: tries to find an existing logout form and submit it
  const logoutBtn = userMenu.querySelector('.logout-action');
  if (logoutBtn) {
    logoutBtn.addEventListener('click', function() {
      const logoutFormToSubmit = document.querySelector('form[action="/logout"]');
      if (logoutFormToSubmit) {
        logoutFormToSubmit.submit();
      }
    });
  }

});

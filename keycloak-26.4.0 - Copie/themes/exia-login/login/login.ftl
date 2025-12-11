<#-- Keycloak Login Template (exia-login) -->
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <title>${realm.displayNameHtml!realm.displayName!} - Sign in</title>
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <link rel="stylesheet" href="${url.resourcesPath}/css/style.css" />
  <link rel="icon" type="image/x-icon" href="${url.resourcesPath}/img/favicon.ico">
  <script defer src="${url.resourcesPath}/js/custom.js"></script>
</head>
<body>
  <div class="left-section">
    <div class="particles" id="particles"></div>
    <div class="logo-container">
      <img src="${url.resourcesPath}/img/logoo.png" alt="Exia Technologies Logo" class="logo" />
      <p class="tagline">Excellence in action, Future in motion</p>
    </div>

    <div class="security-badge">
      <svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
        <path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-2 16l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z"/>
      </svg>
      <span>SSL Secured Connection</span>
    </div>
  </div>

  <div class="right-section">
    <div class="glass">
      <h2>Welcome Back</h2>
      <p>Enter your username and password to access your account</p>

      <form id="kc-form-login" action="${url.loginAction}" method="post">
        <#-- Required hidden inputs by Keycloak -->
        <input type="hidden" name="session_code" value="${sessionCode!}"/>
        <input type="hidden" name="execution" value="${execution!}"/>
        <input type="hidden" name="tab_id" value="${tabId!}"/>

        <div class="form-group">
          <label for="username">Username <span class="required">*</span></label>
          <input tabindex="1" id="username" name="username" type="text" value="${username!}" placeholder="Enter your username" required />
          <span class="input-icon">👤</span>
          <div class="error-message" id="usernameError">${message!""}</div>
        </div>

        <div class="form-group">
          <label for="password">Password <span class="required">*</span></label>
          <input tabindex="2" id="password" name="password" type="password" placeholder="Enter your password" required />
          <span class="password-toggle" id="togglePassword">👁️</span>
          <div class="error-message" id="passwordError"></div>
        </div>

        <div class="options">
          <label>
            <input type="checkbox" id="remember" name="rememberMe" />
            Remember me
          </label>
          <a href="${url.loginResetCredentialsAction! '#'}" id="forgotPassword">Forgot Password?</a>
        </div>

        <button class="btn" type="submit" id="kc-login">Sign In</button>

      </form>
    </div>

    <div class="footer-credit">
      <span class="created-by">Created by: <span class="team-name">Exploitation-Exia-Gr</span></span>
    </div>
  </div>
</body>
</html>

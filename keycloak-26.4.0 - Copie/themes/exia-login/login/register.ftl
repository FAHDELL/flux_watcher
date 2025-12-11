<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <title>Register - ${realm.displayNameHtml?if_exists?then(realm.displayNameHtml, "Register")}</title>
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <link rel="stylesheet" href="${url.resourcesPath}/css/style.css" />
  <script defer src="${url.resourcesPath}/js/custom.js"></script>
</head>
<body>
  <div class="left-section">
    <div class="particles" id="particles"></div>
    <div class="logo-container">
      <img src="${url.resourcesPath}/img/logoo.png" alt="Exia Technologies Logo" class="logo" />
      <p class="tagline">Excellence in action, Future in motion</p>
    </div>
  </div>

  <div class="right-section">
    <div class="glass">
      <h2>Create account</h2>
      <p>Fill the form to create your account</p>

      <form id="kc-register-form" action="${url.registerAction}" method="post">
        <input type="hidden" name="session_code" value="${sessionCode!}"/>
        <input type="hidden" name="execution" value="${execution!}"/>
        <input type="hidden" name="tab_id" value="${tabId!}"/>

        <div class="form-group">
          <label for="email">Email <span class="required">*</span></label>
          <input id="email" name="email" type="email" placeholder="Enter your email" required />
        </div>

        <div class="form-group">
          <label for="reg-username">Username <span class="required">*</span></label>
          <input id="reg-username" name="username" type="text" placeholder="Choose a username" required />
        </div>

        <div class="form-group">
          <label for="reg-password">Password <span class="required">*</span></label>
          <input id="reg-password" name="password" type="password" placeholder="Choose a password" required />
        </div>

        <button class="btn" type="submit">Register</button>

        <div class="signup">
          <p>Already have an account? <a href="${url.loginAction! '#'}">Sign In</a></p>
        </div>
      </form>
    </div>
  </div>
</body>
</html>

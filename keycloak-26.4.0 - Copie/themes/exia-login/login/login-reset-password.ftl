<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <title>Reset Password - ${realm.displayNameHtml?if_exists?then(realm.displayNameHtml, "Reset Password")}</title>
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
      <h2>Reset password</h2>
      <p>Enter your email to receive reset instructions</p>

      <form id="kc-reset-form" action="${url.loginResetCredentialsAction! '#'}" method="post">
        <input type="hidden" name="session_code" value="${sessionCode!}"/>
        <input type="hidden" name="execution" value="${execution!}"/>
        <input type="hidden" name="tab_id" value="${tabId!}"/>

        <div class="form-group">
          <label for="reset-email">Email <span class="required">*</span></label>
          <input id="reset-email" name="email" type="email" placeholder="Enter your email" required />
        </div>

        <button class="btn" type="submit">Send Reset Link</button>
      </form>
    </div>
  </div>
</body>
</html>

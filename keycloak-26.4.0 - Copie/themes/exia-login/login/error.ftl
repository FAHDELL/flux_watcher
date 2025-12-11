<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <title>Error - ${realm.displayNameHtml?if_exists?then(realm.displayNameHtml, "Error")}</title>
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
      <h2>An error occurred</h2>
      <p>${message! "Unexpected error"}</p>
      <div style="margin-top:20px;">
        <a href="${url.loginAction! '#'}" class="btn">Back to Login</a>
      </div>
    </div>
  </div>
</body>
</html>

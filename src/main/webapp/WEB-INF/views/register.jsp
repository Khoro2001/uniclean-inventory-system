<%@ include file="_top.jspf" %>
<div class="auth-card">
  <h1>Create an account</h1>
  <p class="muted">New accounts are storekeepers. A supervisor can change your role.</p>
  <form method="post" action="${ctx}/register" class="stack">
    ${csrfField}
    <label>Username<input name="username" required minlength="3" maxlength="50" pattern="[A-Za-z0-9._\-]{3,50}" value="${fn:escapeXml(form.username)}"></label>
    <label>Email<input type="email" name="email" required maxlength="120" value="${fn:escapeXml(form.email)}"></label>
    <label>Password <small>at least 8 characters, with a letter and a number</small><input type="password" name="password" required minlength="8" autocomplete="new-password"></label>
    <label>Confirm password<input type="password" name="confirm" required minlength="8" autocomplete="new-password"></label>
    <button class="btn primary">Create account</button>
  </form>
  <p class="muted center">Already registered? <a href="${ctx}/login">Sign in</a></p>
</div>
<%@ include file="_bottom.jspf" %>

<%@ include file="_top.jspf" %>
<div class="auth-card">
  <div class="auth-brand"><img src="${ctx}/assets/favicon.svg" alt="" width="44" height="44"><div><h1>UniClean</h1><p>Cleaning store inventory and issuance</p></div></div>
  <form method="post" action="${ctx}/login" class="stack">
    ${csrfField}
    <input type="hidden" name="next" value="${fn:escapeXml(param.next)}">
    <label>Username or email<input name="username" required autofocus autocomplete="username" value="${fn:escapeXml(form.username)}"></label>
    <label>Password<input type="password" name="password" required autocomplete="current-password"></label>
    <button class="btn primary">Sign in</button>
  </form>
  <p class="muted center">New storekeeper? <a href="${ctx}/register">Create an account</a></p>
  <div class="demo">
    <strong>Sample accounts</strong>
    <span>supervisor / Supervisor123</span>
    <span>storekeeper / Storekeeper123</span>
  </div>
</div>
<%@ include file="_bottom.jspf" %>

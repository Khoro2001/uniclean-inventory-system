<%@ include file="_top.jspf" %>
<div class="head"><h1>My account</h1></div>
<div class="card narrow">
  <p><strong>${fn:escapeXml(me.username)}</strong> · ${fn:escapeXml(me.email)} · ${me.role == 'SUPERVISOR' ? 'Supervisor' : 'Storekeeper'}</p>
  <h2>Change password</h2>
  <form method="post" action="${ctx}/account" class="stack">
    ${csrfField}
    <label>Current password<input type="password" name="current" required autocomplete="current-password"></label>
    <label>New password<input type="password" name="password" required minlength="8" autocomplete="new-password"></label>
    <label>Confirm new password<input type="password" name="confirm" required minlength="8" autocomplete="new-password"></label>
    <button class="btn primary">Change password</button>
  </form>
</div>
<%@ include file="_bottom.jspf" %>

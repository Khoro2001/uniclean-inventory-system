<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Users</h1><p class="muted">Storekeepers run the store. Supervisors also see the history and usage reports, delete records and manage users.</p></div></div>
<div class="card flush">
<table class="table">
  <thead><tr><th>User</th><th>Role</th><th class="num">Issues recorded</th><th>Joined</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="u" items="${users}">
    <tr class="${u.active ? '' : 'inactive'}">
      <td><strong>${fn:escapeXml(u.username)}</strong><small>${fn:escapeXml(u.email)}</small></td>
      <td>
        <form method="post" action="${ctx}/users/role" class="inline">${csrfField}<input type="hidden" name="id" value="${u.id}">
          <select name="role" onchange="this.form.submit()" ${u.id == me.id ? 'disabled' : ''}>
            <option value="STOREKEEPER" ${u.role == 'STOREKEEPER' ? 'selected' : ''}>Storekeeper</option>
            <option value="SUPERVISOR" ${u.role == 'SUPERVISOR' ? 'selected' : ''}>Supervisor</option>
          </select>
        </form>
      </td>
      <td class="num">${u.issues}</td>
      <td><fmt:formatDate value="${u.createdAt}" pattern="dd MMM yyyy"/></td>
      <td class="actions">
        <c:if test="${u.id != me.id}">
          <form method="post" action="${ctx}/users/toggle">${csrfField}<input type="hidden" name="id" value="${u.id}"><button class="link ${u.active ? 'danger' : ''}">${u.active ? 'Deactivate' : 'Reactivate'}</button></form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>
<%@ include file="_bottom.jspf" %>

<%@ include file="_top.jspf" %>
<div class="head"><h1>Cleaners</h1><a class="btn primary" href="${ctx}/cleaners/edit">Add cleaner</a></div>
<div class="card flush">
<table class="table">
  <thead><tr><th>Cleaner</th><th>Department or building</th><th class="num">Issues (30 days)</th><th>Last issue</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="c" items="${cleaners}">
    <tr class="${c.active ? '' : 'inactive'}">
      <td><strong>${fn:escapeXml(c.fullName)}</strong><small>${fn:escapeXml(c.employeeNo)} ${fn:escapeXml(c.phone)}</small></td>
      <td>${fn:escapeXml(c.department)}</td>
      <td class="num">${c.issues30d}</td>
      <td><c:choose><c:when test="${empty c.lastIssue}">—</c:when><c:otherwise><fmt:formatDate value="${c.lastIssue}" pattern="dd MMM yyyy"/></c:otherwise></c:choose></td>
      <td class="actions">
        <a href="${ctx}/cleaners/edit?id=${c.id}">Edit</a>
        <form method="post" action="${ctx}/cleaners/toggle">${csrfField}<input type="hidden" name="id" value="${c.id}"><button class="link">${c.active ? 'Deactivate' : 'Reactivate'}</button></form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty cleaners}"><tr><td colspan="5" class="muted center">No cleaners yet.</td></tr></c:if>
  </tbody>
</table>
</div>
<%@ include file="_bottom.jspf" %>

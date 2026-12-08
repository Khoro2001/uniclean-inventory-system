<%@ include file="_top.jspf" %>
<div class="head"><h1>Suppliers</h1><a class="btn primary" href="${ctx}/suppliers/edit">Add supplier</a></div>
<div class="card flush">
<table class="table">
  <thead><tr><th>Supplier</th><th>Contact</th><th class="num">Materials</th><th>Last delivery</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="s" items="${suppliers}">
    <tr>
      <td><strong>${fn:escapeXml(s.name)}</strong><small>${fn:escapeXml(s.address)}</small></td>
      <td>${fn:escapeXml(s.contactPerson)}<small>${fn:escapeXml(s.phone)} ${fn:escapeXml(s.email)}</small></td>
      <td class="num">${s.materials}</td>
      <td><c:choose><c:when test="${empty s.lastDelivery}">—</c:when><c:otherwise><fmt:formatDate value="${s.lastDelivery}" pattern="dd MMM yyyy"/></c:otherwise></c:choose></td>
      <td class="actions">
        <a href="${ctx}/suppliers/edit?id=${s.id}">Edit</a>
        <c:if test="${me.role == 'SUPERVISOR'}">
          <form method="post" action="${ctx}/suppliers/delete" onsubmit="return confirm('Delete this supplier? Its materials are kept.')">${csrfField}<input type="hidden" name="id" value="${s.id}"><button class="link danger">Delete</button></form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty suppliers}"><tr><td colspan="5" class="muted center">No suppliers yet.</td></tr></c:if>
  </tbody>
</table>
</div>
<%@ include file="_bottom.jspf" %>

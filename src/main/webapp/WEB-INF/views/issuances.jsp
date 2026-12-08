<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Recent issuances</h1><p class="muted">The latest 50. Use the issuance history report to filter and export.</p></div><a class="btn primary" href="${ctx}/issuances/new">Issue stock</a></div>
<div class="card flush">
<table class="table">
  <thead><tr><th>When</th><th>Material</th><th class="num">Quantity</th><th>Cleaner</th><th>Issued by</th></tr></thead>
  <tbody>
  <c:forEach var="r" items="${issuances}">
    <tr>
      <td><fmt:formatDate value="${r.issuedAt}" pattern="dd MMM yyyy HH:mm"/></td>
      <td>${fn:escapeXml(r.material)}<small>${fn:escapeXml(r.notes)}</small></td>
      <td class="num">${r.quantity} ${fn:escapeXml(r.unit)}</td>
      <td>${fn:escapeXml(r.cleaner)}<small>${fn:escapeXml(r.department)}</small></td>
      <td>${fn:escapeXml(r.issuedBy)}</td>
    </tr>
  </c:forEach>
  <c:if test="${empty issuances}"><tr><td colspan="5" class="muted center">Nothing issued yet.</td></tr></c:if>
  </tbody>
</table>
</div>
<%@ include file="_bottom.jspf" %>

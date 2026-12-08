<%@ include file="_top.jspf" %>
<div class="head"><h1>Reports</h1></div>
<%@ include file="_reports_nav.jspf" %>
<form class="filters" method="get" action="${ctx}/reports/history">
  <%@ include file="_period.jspf" %>
  <label>Cleaner<select name="cleanerId"><option value="">All</option><c:forEach var="c" items="${cleaners}"><option value="${c.id}" ${c.id == param.cleanerId ? 'selected' : ''}>${fn:escapeXml(c.fullName)}</option></c:forEach></select></label>
  <label>Material<select name="materialId"><option value="">All</option><c:forEach var="m" items="${materials}"><option value="${m.id}" ${m.id == param.materialId ? 'selected' : ''}>${fn:escapeXml(m.name)}</option></c:forEach></select></label>
  <label>Department<select name="department"><option value="">All</option><c:forEach var="d" items="${departments}"><option ${d.department == param.department ? 'selected' : ''}>${fn:escapeXml(d.department)}</option></c:forEach></select></label>
  <button class="btn">Apply</button>
  <button class="btn" name="format" value="csv">Download CSV</button>
</form>
<p class="muted">${fn:length(rows)} issuances, ${totalUnits} units.</p>
<div class="card flush">
<table class="table">
  <thead><tr><th>When</th><th>Material</th><th class="num">Quantity</th><th>Cleaner</th><th>Department</th><th>Issued by</th></tr></thead>
  <tbody>
  <c:forEach var="r" items="${rows}">
    <tr>
      <td><fmt:formatDate value="${r.issuedAt}" pattern="dd MMM yyyy HH:mm"/></td>
      <td>${fn:escapeXml(r.material)}<small>${fn:escapeXml(r.notes)}</small></td>
      <td class="num">${r.quantity} ${fn:escapeXml(r.unit)}</td>
      <td>${fn:escapeXml(r.cleaner)}<small>${fn:escapeXml(r.employeeNo)}</small></td>
      <td>${fn:escapeXml(r.department)}</td>
      <td>${fn:escapeXml(r.issuedBy)}</td>
    </tr>
  </c:forEach>
  <c:if test="${empty rows}"><tr><td colspan="6" class="muted center">No issuances match these filters.</td></tr></c:if>
  </tbody>
</table>
</div>
<%@ include file="_bottom.jspf" %>

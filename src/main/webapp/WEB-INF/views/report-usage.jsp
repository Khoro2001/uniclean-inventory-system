<%@ include file="_top.jspf" %>
<div class="head"><h1>Reports</h1></div>
<%@ include file="_reports_nav.jspf" %>
<form class="filters" method="get" action="${ctx}/reports/usage">
  <%@ include file="_period.jspf" %>
  <button class="btn">Apply</button>
  <button class="btn" name="format" value="csv">Download CSV</button>
</form>
<div class="grid2 wide-left">
  <section class="card">
    <h2>By material</h2>
    <table class="table compact">
      <thead><tr><th>Material</th><th></th><th class="num">Units</th><th class="num">Per 30 days</th><th class="num">In stock</th></tr></thead>
      <tbody>
      <c:forEach var="r" items="${byMaterial}">
        <tr>
          <td>${fn:escapeXml(r.material)}<small>${r.issues} issues</small></td>
          <td class="barcell"><i style="width:${r.units * 100 / maxUnits}%"></i></td>
          <td class="num">${r.units} ${fn:escapeXml(r.unit)}</td>
          <td class="num">${r.per30Days}</td>
          <td class="num">${r.quantityAvailable}</td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </section>
  <section class="card">
    <h2>By department</h2>
    <table class="table compact">
      <thead><tr><th>Department</th><th class="num">Issues</th><th class="num">Units</th></tr></thead>
      <tbody>
      <c:forEach var="r" items="${byDepartment}">
        <tr><td>${fn:escapeXml(r.department)}<small>${r.cleaners} cleaner${r.cleaners == 1 ? '' : 's'}</small></td><td class="num">${r.issues}</td><td class="num">${r.units}</td></tr>
      </c:forEach>
      <c:if test="${empty byDepartment}"><tr><td colspan="3" class="muted">Nothing issued in this period.</td></tr></c:if>
      </tbody>
    </table>
  </section>
</div>
<%@ include file="_bottom.jspf" %>

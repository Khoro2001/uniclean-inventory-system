<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Reports</h1></div><a class="btn" href="${ctx}/reports/${report}?format=csv">Download CSV</a></div>
<%@ include file="_reports_nav.jspf" %>
<div class="card flush">
<table class="table">
  <thead><tr><th>Material</th><th>Status</th><th class="num">In stock</th><th class="num">Reorder at</th><th class="num">Used (30 days)</th><th class="num">Suggested order</th><th>Supplier</th></tr></thead>
  <tbody>
  <c:forEach var="r" items="${rows}">
    <tr>
      <td><strong>${fn:escapeXml(r.name)}</strong></td>
      <td><span class="pill ${r.status == 'OK' ? 'ok' : r.status == 'Reorder' ? 'low' : 'out'}">${r.status}</span></td>
      <td class="num">${r.quantityAvailable} ${fn:escapeXml(r.unit)}</td>
      <td class="num">${r.reorderLevel}</td>
      <td class="num">${r.used30d}</td>
      <td class="num">${r.suggestedOrder == 0 ? '—' : r.suggestedOrder}</td>
      <td>${fn:escapeXml(r.supplier)}<small>${fn:escapeXml(r.supplierPhone)}</small></td>
    </tr>
  </c:forEach>
  <c:if test="${empty rows}"><tr><td colspan="7" class="muted center">${report == 'low-stock' ? 'Nothing is low. Every material is above its reorder level.' : 'No materials yet.'}</td></tr></c:if>
  </tbody>
</table>
</div>
<p class="muted small">Suggested order tops a material up to twice its reorder level.</p>
<%@ include file="_bottom.jspf" %>

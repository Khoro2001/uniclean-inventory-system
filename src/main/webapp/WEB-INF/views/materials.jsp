<%@ include file="_top.jspf" %>
<div class="head">
  <div><h1>Materials</h1><p class="muted">Stock changes only through issuing and receiving, so every movement is recorded.</p></div>
  <a class="btn primary" href="${ctx}/materials/edit">Add material</a>
</div>
<form class="filters" method="get" action="${ctx}/materials">
  <input type="search" name="q" placeholder="Search materials" value="${fn:escapeXml(param.q)}">
  <label class="check"><input type="checkbox" name="status" value="low" ${param.status == 'low' ? 'checked' : ''} onchange="this.form.submit()"> Low stock only</label>
  <button class="btn">Search</button>
</form>
<div class="card flush">
<table class="table">
  <thead><tr><th>Material</th><th>Supplier</th><th class="num">In stock</th><th class="num">Reorder at</th><th class="num">Used (30 days)</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="m" items="${materials}">
    <tr>
      <td><strong>${fn:escapeXml(m.name)}</strong><small>${fn:escapeXml(m.description)}</small></td>
      <td>${empty m.supplier ? '—' : fn:escapeXml(m.supplier)}</td>
      <td class="num"><span class="pill ${m.quantityAvailable == 0 ? 'out' : m.quantityAvailable <= m.reorderLevel ? 'low' : 'ok'}">${m.quantityAvailable} ${fn:escapeXml(m.unit)}</span></td>
      <td class="num">${m.reorderLevel}</td>
      <td class="num">${m.used30d}</td>
      <td class="actions">
        <a href="${ctx}/materials/receive?id=${m.id}">Receive</a>
        <a href="${ctx}/materials/edit?id=${m.id}">Edit</a>
        <c:if test="${me.role == 'SUPERVISOR'}">
          <form method="post" action="${ctx}/materials/delete" onsubmit="return confirm('Delete this material?')">${csrfField}<input type="hidden" name="id" value="${m.id}"><button class="link danger">Delete</button></form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty materials}"><tr><td colspan="6" class="muted center">No materials match.</td></tr></c:if>
  </tbody>
</table>
</div>
<%@ include file="_bottom.jspf" %>

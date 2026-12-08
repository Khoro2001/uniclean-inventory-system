<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Receive stock</h1><p class="muted">${fn:escapeXml(material.name)}: ${material.quantityAvailable} ${fn:escapeXml(material.unit)} in stock, reorder at ${material.reorderLevel}.</p></div></div>
<div class="grid2">
  <form method="post" action="${ctx}/materials/receive" class="card stack">
    ${csrfField}
    <input type="hidden" name="id" value="${material.id}">
    <label>Quantity received (${fn:escapeXml(material.unit)})<input type="number" name="quantity" min="1" required autofocus value="${fn:escapeXml(form.quantity)}"></label>
    <label>Supplier
      <select name="supplierId">
        <option value="">Unknown</option>
        <c:forEach var="s" items="${suppliers}">
          <option value="${s.id}" ${s.id == material.supplierId ? 'selected' : ''}>${fn:escapeXml(s.name)}</option>
        </c:forEach>
      </select>
    </label>
    <label>Delivery note or invoice number<input name="reference" maxlength="60" value="${fn:escapeXml(form.reference)}"></label>
    <div class="row end"><a class="btn" href="${ctx}/materials">Cancel</a><button class="btn primary">Add to stock</button></div>
  </form>
  <section class="card">
    <h2>Recent deliveries</h2>
    <table class="table compact">
      <tbody>
      <c:forEach var="r" items="${receipts}">
        <tr><td><fmt:formatDate value="${r.receivedAt}" pattern="dd MMM yyyy"/></td><td class="num">+${r.quantity}</td><td>${fn:escapeXml(r.supplier)}<small>${fn:escapeXml(r.reference)}</small></td><td>${fn:escapeXml(r.receivedBy)}</td></tr>
      </c:forEach>
      <c:if test="${empty receipts}"><tr><td class="muted">No deliveries recorded yet.</td></tr></c:if>
      </tbody>
    </table>
  </section>
</div>
<%@ include file="_bottom.jspf" %>

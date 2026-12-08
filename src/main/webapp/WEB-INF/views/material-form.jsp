<%@ include file="_top.jspf" %>
<div class="head"><h1>${fn:escapeXml(title)}</h1></div>
<form method="post" action="${ctx}/materials/edit" class="card narrow stack">
  ${csrfField}
  <input type="hidden" name="id" value="${form.id}">
  <label>Name<input name="name" required maxlength="120" value="${fn:escapeXml(form.name)}"></label>
  <label>Description<input name="description" maxlength="255" value="${fn:escapeXml(form.description)}"></label>
  <div class="row">
    <label>Unit <small>bottle, case, box…</small><input name="unit" required maxlength="30" value="${fn:escapeXml(form.unit)}"></label>
    <label>Reorder level<input type="number" name="reorderLevel" min="0" required value="${empty form.reorderLevel ? 5 : form.reorderLevel}"></label>
  </div>
  <c:if test="${empty form.id}">
    <label>Opening stock<input type="number" name="quantityAvailable" min="0" required value="${empty form.quantityAvailable ? 0 : form.quantityAvailable}"></label>
  </c:if>
  <label>Supplier
    <select name="supplierId">
      <option value="">None</option>
      <c:forEach var="s" items="${suppliers}">
        <option value="${s.id}" ${s.id == form.supplierId ? 'selected' : ''}>${fn:escapeXml(s.name)}</option>
      </c:forEach>
    </select>
  </label>
  <div class="row end"><a class="btn" href="${ctx}/materials">Cancel</a><button class="btn primary">Save</button></div>
</form>
<%@ include file="_bottom.jspf" %>

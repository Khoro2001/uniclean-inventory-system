<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Issue stock</h1><p class="muted">Stock is deducted straight away. You cannot issue more than is on the shelf.</p></div><a class="btn" href="${ctx}/issuances">Recent issuances</a></div>
<form method="post" action="${ctx}/issuances/new" class="card narrow stack" id="issue">
  ${csrfField}
  <label>Material
    <select name="materialId" required id="material">
      <option value="">Choose a material</option>
      <c:forEach var="m" items="${materials}">
        <option value="${m.id}" data-stock="${m.quantityAvailable}" data-unit="${fn:escapeXml(m.unit)}" ${m.quantityAvailable == 0 ? 'disabled' : ''} ${m.id == form.materialId ? 'selected' : ''}>
          ${fn:escapeXml(m.name)} (${m.quantityAvailable} ${fn:escapeXml(m.unit)}${m.quantityAvailable == 0 ? ', out of stock' : m.quantityAvailable <= m.reorderLevel ? ', low' : ''})
        </option>
      </c:forEach>
    </select>
  </label>
  <label>Cleaner
    <select name="cleanerId" required>
      <option value="">Choose a cleaner</option>
      <c:forEach var="c" items="${cleaners}">
        <option value="${c.id}" ${c.id == form.cleanerId ? 'selected' : ''}>${fn:escapeXml(c.fullName)} · ${fn:escapeXml(c.department)} (${fn:escapeXml(c.employeeNo)})</option>
      </c:forEach>
    </select>
  </label>
  <label>Quantity <small id="stock-hint"></small><input type="number" name="quantity" id="qty" min="1" required value="${empty form.quantity ? 1 : fn:escapeXml(form.quantity)}"></label>
  <label>Notes <small>optional</small><input name="notes" maxlength="255" value="${fn:escapeXml(form.notes)}"></label>
  <button class="btn primary">Issue</button>
</form>
<script>
  // Shows the stock on hand and stops the quantity going above it. The server checks again.
  const sel = document.getElementById('material'), qty = document.getElementById('qty'), hint = document.getElementById('stock-hint');
  function sync() {
    const o = sel.selectedOptions[0];
    if (!o || !o.dataset.stock) { hint.textContent = ''; qty.removeAttribute('max'); return; }
    qty.max = o.dataset.stock;
    hint.textContent = o.dataset.stock + ' ' + o.dataset.unit + ' available';
  }
  sel.addEventListener('change', sync); sync();
</script>
<%@ include file="_bottom.jspf" %>

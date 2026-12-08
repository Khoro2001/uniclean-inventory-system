<%@ include file="_top.jspf" %>
<div class="head"><div><h1>Import data</h1><p class="muted">Load materials, suppliers or cleaners from a CSV file, for example saved from Excel.</p></div></div>
<div class="grid2">
  <form method="post" action="${ctx}/import?_csrf=${sessionScope.csrf}" enctype="multipart/form-data" class="card stack">
    <label>What are you importing?
      <select name="kind" required>
        <option value="materials">Materials (stock list or stock-take)</option>
        <option value="suppliers">Suppliers</option>
        <option value="cleaners">Cleaners</option>
      </select>
    </label>
    <label>CSV file<input type="file" name="file" accept=".csv,text/csv" required></label>
    <button class="btn primary">Import</button>
    <c:if test="${not empty result}">
      <div class="alert ${empty result.problems ? 'ok' : 'warn'}">
        ${result.rows} rows read: ${result.added} added, ${result.updated} updated<c:if test="${not empty result.problems}">, ${fn:length(result.problems)} skipped</c:if>.
      </div>
      <c:if test="${not empty result.problems}"><ul class="problems"><c:forEach var="p" items="${result.problems}"><li>${fn:escapeXml(p)}</li></c:forEach></ul></c:if>
    </c:if>
  </form>
  <section class="card">
    <h2>File layout</h2>
    <p class="muted">The first row holds the column names below, in any order. Download a template to start from.</p>
    <dl class="layout">
      <dt>Materials <a href="${ctx}/import?template=materials">template</a></dt>
      <dd><code>name, unit, quantity_available, reorder_level, description, supplier</code><br>Matched on name. An existing material takes the new stock count, as in a stock-take. The supplier must already exist.</dd>
      <dt>Suppliers <a href="${ctx}/import?template=suppliers">template</a></dt>
      <dd><code>name, contact_person, phone, email, address</code><br>Matched on name.</dd>
      <dt>Cleaners <a href="${ctx}/import?template=cleaners">template</a></dt>
      <dd><code>employee_no, first_name, last_name, department, phone</code><br>Matched on employee number.</dd>
    </dl>
  </section>
</div>
<%@ include file="_bottom.jspf" %>

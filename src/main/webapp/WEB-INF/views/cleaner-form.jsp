<%@ include file="_top.jspf" %>
<div class="head"><h1>${fn:escapeXml(title)}</h1></div>
<form method="post" action="${ctx}/cleaners/edit" class="card narrow stack">
  ${csrfField}
  <input type="hidden" name="id" value="${form.id}">
  <div class="row">
    <label>First name<input name="firstName" required maxlength="100" value="${fn:escapeXml(form.firstName)}"></label>
    <label>Last name<input name="lastName" required maxlength="100" value="${fn:escapeXml(form.lastName)}"></label>
  </div>
  <div class="row">
    <label>Employee number<input name="employeeNo" required maxlength="20" placeholder="CL-1009" value="${fn:escapeXml(form.employeeNo)}"></label>
    <label>Phone<input type="tel" name="phone" maxlength="20" value="${fn:escapeXml(form.phone)}"></label>
  </div>
  <label>Department or building<input name="department" required maxlength="100" list="departments" value="${fn:escapeXml(form.department)}"></label>
  <datalist id="departments"><c:forEach var="d" items="${departments}"><option value="${fn:escapeXml(d.department)}"></c:forEach></datalist>
  <div class="row end"><a class="btn" href="${ctx}/cleaners">Cancel</a><button class="btn primary">Save</button></div>
</form>
<%@ include file="_bottom.jspf" %>

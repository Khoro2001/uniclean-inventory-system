<%@ include file="_top.jspf" %>
<div class="head"><h1>${fn:escapeXml(title)}</h1></div>
<form method="post" action="${ctx}/suppliers/edit" class="card narrow stack">
  ${csrfField}
  <input type="hidden" name="id" value="${form.id}">
  <label>Supplier name<input name="name" required maxlength="120" value="${fn:escapeXml(form.name)}"></label>
  <label>Contact person<input name="contactPerson" required maxlength="100" value="${fn:escapeXml(form.contactPerson)}"></label>
  <div class="row">
    <label>Phone<input type="tel" name="phone" maxlength="20" value="${fn:escapeXml(form.phone)}"></label>
    <label>Email<input type="email" name="email" maxlength="120" value="${fn:escapeXml(form.email)}"></label>
  </div>
  <label>Address<textarea name="address" rows="2" maxlength="500">${fn:escapeXml(form.address)}</textarea></label>
  <div class="row end"><a class="btn" href="${ctx}/suppliers">Cancel</a><button class="btn primary">Save</button></div>
</form>
<%@ include file="_bottom.jspf" %>

<%@ page isErrorPage="true" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}" />
<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>${code} · UniClean</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css"></head>
<body><main class="auth"><div class="auth-card center">
  <p class="big">${code}</p>
  <h1>${code == 404 ? 'Not found' : code == 403 ? 'Not allowed' : 'Something went wrong'}</h1>
  <p class="muted">${fn:escapeXml(code == 500 ? 'The error has been logged. Try again, and if it keeps happening tell your supervisor.' : requestScope['jakarta.servlet.error.message'])}</p>
  <a class="btn primary" href="${pageContext.request.contextPath}/dashboard">Back to the dashboard</a>
</div></main></body></html>

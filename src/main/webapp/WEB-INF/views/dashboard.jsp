<%@ include file="_top.jspf" %>
<div class="head">
  <div><p class="eyebrow">Good day, ${fn:escapeXml(me.username)}</p><h1>Store dashboard</h1></div>
  <a class="btn primary" href="${ctx}/issuances/new">Issue stock</a>
</div>
<div class="tiles">
  <a class="tile" href="${ctx}/materials"><span>Materials</span><b>${stats.materials}</b></a>
  <a class="tile ${stats.lowStock > 0 ? 'warn' : ''}" href="${ctx}/reports/low-stock"><span>At or below reorder level</span><b>${stats.lowStock}</b><small>${stats.outOfStock} out of stock</small></a>
  <a class="tile" href="${ctx}/cleaners"><span>Active cleaners</span><b>${stats.cleaners}</b></a>
  <div class="tile"><span>Issues this month</span><b>${stats.issuesThisMonth}</b><small>${stats.unitsThisWeek} units in the last 7 days</small></div>
</div>
<div class="grid2">
  <section class="card">
    <h2>Low-stock alerts</h2>
    <c:choose>
      <c:when test="${empty lowStock}"><p class="muted">Every material is above its reorder level.</p></c:when>
      <c:otherwise>
        <ul class="alerts">
          <c:forEach var="m" items="${lowStock}">
            <li class="${m.quantityAvailable == 0 ? 'out' : ''}">
              <div><strong>${fn:escapeXml(m.name)}</strong><small>${fn:escapeXml(m.supplier)} ${fn:escapeXml(m.supplierPhone)}</small></div>
              <div class="num">${m.quantityAvailable} <small>/ reorder at ${m.reorderLevel}</small></div>
              <a class="btn small" href="${ctx}/materials/receive?id=${m.id}">Receive</a>
            </li>
          </c:forEach>
        </ul>
      </c:otherwise>
    </c:choose>
  </section>
  <section class="card">
    <h2>Units issued, last 14 days</h2>
    <div class="bars" role="img" aria-label="Units issued per day">
      <c:forEach var="d" items="${daily}">
        <div class="bar" title="${d.day}: ${d.units} units"><i style="height:${d.units * 100 / dailyMax}%"></i><span>${fn:substring(d.day, 0, 2)}</span></div>
      </c:forEach>
    </div>
    <h2>Recent issuances</h2>
    <table class="table compact">
      <tbody>
      <c:forEach var="r" items="${recent}">
        <tr><td><fmt:formatDate value="${r.issuedAt}" pattern="dd MMM HH:mm"/></td><td>${fn:escapeXml(r.material)}</td><td class="num">${r.quantity}</td><td>${fn:escapeXml(r.cleaner)}<small>${fn:escapeXml(r.department)}</small></td></tr>
      </c:forEach>
      </tbody>
    </table>
    <a href="${ctx}/issuances">All issuances →</a>
  </section>
</div>
<%@ include file="_bottom.jspf" %>

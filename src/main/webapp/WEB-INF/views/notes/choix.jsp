<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Mes modules</h1>

<table>
  <tr><th>Code</th><th>Intitulé</th><th>Filière</th><th>Coef.</th><th>Actions</th></tr>
  <c:forEach items="${modules}" var="m">
    <tr>
      <td><c:out value="${m.code}"/></td>
      <td><c:out value="${m.intitule}"/></td>
      <td><c:out value="${m.filiere.code}"/></td>
      <td><c:out value="${m.coefficient}"/></td>
      <td><a href="<c:url value='/notes'><c:param name='module' value='${m.id}'/></c:url>">Saisir les notes</a>
        · <a href="<c:url value='/notes'><c:param name='module' value='${m.id}'/><c:param name='export' value='csv'/></c:url>">CSV</a></td>
    </tr>
  </c:forEach>
  <c:if test="${empty modules}">
    <tr><td colspan="5">Aucun module ne vous est assigné.</td></tr>
  </c:if>
</table>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

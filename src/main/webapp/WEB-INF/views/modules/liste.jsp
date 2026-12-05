<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Modules</h1>

<p>
  <a class="bouton" href="<c:url value='/modules'><c:param name='action' value='nouveau'/></c:url>">Nouveau module</a>
</p>

<table>
  <tr><th>Code</th><th>Intitulé</th><th>Coef.</th><th>Filière</th><th>Enseignant</th><th>Actions</th></tr>
  <c:forEach items="${modules}" var="m">
    <tr>
      <td><c:out value="${m.code}"/></td>
      <td><c:out value="${m.intitule}"/></td>
      <td><c:out value="${m.coefficient}"/></td>
      <td><c:out value="${m.filiere.code}"/></td>
      <td><c:out value="${m.enseignant.nomComplet}" default="— non assigné —"/></td>
      <td class="actions">
        <a href="<c:url value='/modules'><c:param name='action' value='modifier'/><c:param name='id' value='${m.id}'/></c:url>">Modifier</a>
        <form method="post" action="<c:url value='/modules'/>"
              onsubmit="return confirm('Supprimer ce module ?');">
          <input type="hidden" name="action" value="supprimer">
          <input type="hidden" name="id" value="${m.id}">
          <button type="submit">Supprimer</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty modules}">
    <tr><td colspan="6">Aucun module.</td></tr>
  </c:if>
</table>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
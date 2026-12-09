<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Modules</h1>

<p>
  <a class="bouton" href="<c:url value='/modules'><c:param name='action' value='nouveau'/></c:url>">Nouveau module</a>
</p>
<p>Les modules qui ont déjà des notes ne peuvent pas être supprimés.</p>

<table>
  <tr>
    <th><a href="<c:url value='/modules'><c:param name='tri' value='code'/><c:param name='direction' value='${tri == "code" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Code <c:if test="${tri == 'code'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/modules'><c:param name='tri' value='intitule'/><c:param name='direction' value='${tri == "intitule" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Intitulé <c:if test="${tri == 'intitule'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/modules'><c:param name='tri' value='coefficient'/><c:param name='direction' value='${tri == "coefficient" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Coef. <c:if test="${tri == 'coefficient'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/modules'><c:param name='tri' value='filiere'/><c:param name='direction' value='${tri == "filiere" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Filière <c:if test="${tri == 'filiere'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/modules'><c:param name='tri' value='enseignant'/><c:param name='direction' value='${tri == "enseignant" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Enseignant <c:if test="${tri == 'enseignant'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th>Actions</th>
  </tr>
  <c:forEach items="${modules}" var="m">
    <tr>
      <td><c:out value="${m.code}"/></td>
      <td><c:out value="${m.intitule}"/></td>
      <td><c:out value="${m.coefficient}"/></td>
      <td><c:out value="${m.filiere.code}"/></td>
      <td><c:out value="${m.enseignant.nomComplet}" default="— non assigné —"/></td>
      <td class="actions">
        <a href="<c:url value='/notes'><c:param name='module' value='${m.id}'/><c:param name='export' value='csv'/></c:url>">CSV notes</a>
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

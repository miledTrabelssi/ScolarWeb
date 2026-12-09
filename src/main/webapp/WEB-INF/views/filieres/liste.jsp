<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Filières</h1>

<p>
  <a class="bouton" href="<c:url value='/filieres'><c:param name='action' value='nouveau'/></c:url>">Nouvelle filière</a>
</p>

<table>
  <tr>
    <th><a href="<c:url value='/filieres'><c:param name='tri' value='code'/><c:param name='direction' value='${tri == "code" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Code <c:if test="${tri == 'code'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/filieres'><c:param name='tri' value='libelle'/><c:param name='direction' value='${tri == "libelle" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Libellé <c:if test="${tri == 'libelle'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th>Actions</th>
  </tr>
  <c:forEach items="${filieres}" var="f">
    <tr>
      <td><c:out value="${f.code}"/></td>
      <td><c:out value="${f.libelle}"/></td>
      <td class="actions">
        <a href="<c:url value='/filieres'><c:param name='action' value='modifier'/><c:param name='id' value='${f.id}'/></c:url>">Modifier</a>
        <form method="post" action="<c:url value='/filieres'/>"
              onsubmit="return confirm('Supprimer cette filière ?');">
          <input type="hidden" name="action" value="supprimer">
          <input type="hidden" name="id" value="${f.id}">
          <button type="submit">Supprimer</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty filieres}">
    <tr><td colspan="3">Aucune filière.</td></tr>
  </c:if>
</table>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

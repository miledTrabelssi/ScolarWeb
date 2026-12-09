<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Étudiants</h1>

<form class="recherche" method="get" action="<c:url value='/etudiants'/>">
  <input type="text" name="q" placeholder="Nom, prénom ou matricule" value="<c:out value='${q}'/>">
  <select name="filiere">
    <option value="0">Toutes les filières</option>
    <c:forEach items="${filieres}" var="f">
      <option value="${f.id}" ${f.id == filiereId ? 'selected' : ''}><c:out value="${f.code}"/></option>
    </c:forEach>
  </select>
  <button type="submit">Rechercher</button>
  <a href="<c:url value='/etudiants'/>">Réinitialiser</a>
</form>

<c:if test="${sessionScope.utilisateur.role == 'ADMIN'}">
  <p><a class="bouton" href="<c:url value='/etudiants'><c:param name='action' value='nouveau'/></c:url>">Nouvel étudiant</a></p>
</c:if>

<p><c:out value="${total}"/> étudiant(s) trouvé(s).</p>

<table>
  <tr>
    <th><a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='matricule'/><c:param name='direction' value='${tri == "matricule" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Matricule <c:if test="${tri == 'matricule'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='nom'/><c:param name='direction' value='${tri == "nom" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Nom <c:if test="${tri == 'nom'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='prenom'/><c:param name='direction' value='${tri == "prenom" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Prénom <c:if test="${tri == 'prenom'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='email'/><c:param name='direction' value='${tri == "email" and direction == "asc" ? "desc" : "asc"}'/></c:url>">E-mail <c:if test="${tri == 'email'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th><a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='filiere'/><c:param name='direction' value='${tri == "filiere" and direction == "asc" ? "desc" : "asc"}'/></c:url>">Filière <c:if test="${tri == 'filiere'}">${direction == 'asc' ? '↑' : '↓'}</c:if></a></th>
    <th>Relevé</th>
    <c:if test="${sessionScope.utilisateur.role == 'ADMIN'}"><th>Actions</th></c:if>
  </tr>
  <c:forEach items="${etudiants}" var="e">
    <tr>
      <td><c:out value="${e.matricule}"/></td>
      <td><c:out value="${e.nom}"/></td>
      <td><c:out value="${e.prenom}"/></td>
      <td><c:out value="${e.email}"/></td>
      <td><c:out value="${e.filiere.code}"/></td>
      <td><a href="<c:url value='/releve'><c:param name='etudiant' value='${e.id}'/></c:url>">Voir</a></td>
      <c:if test="${sessionScope.utilisateur.role == 'ADMIN'}">
        <td class="actions">
          <a href="<c:url value='/etudiants'><c:param name='action' value='modifier'/><c:param name='id' value='${e.id}'/></c:url>">Modifier</a>
          <form method="post" action="<c:url value='/etudiants'/>"
                onsubmit="return confirm('Supprimer cet étudiant et toutes ses notes ?');">
            <input type="hidden" name="action" value="supprimer">
            <input type="hidden" name="id" value="${e.id}">
            <button type="submit">Supprimer</button>
          </form>
        </td>
      </c:if>
    </tr>
  </c:forEach>
  <c:if test="${empty etudiants}">
    <tr><td colspan="${sessionScope.utilisateur.role == 'ADMIN' ? 7 : 6}">Aucun étudiant.</td></tr>
  </c:if>
</table>

<c:if test="${nbPages > 1}">
  <p class="pagination">
    <c:if test="${page > 1}">
          <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='${tri}'/><c:param name='direction' value='${direction}'/><c:param name='page' value='${page - 1}'/></c:url>">« Précédent</a>
    </c:if>
    <c:forEach begin="1" end="${nbPages}" var="p">
      <c:choose>
        <c:when test="${p == page}"><span class="courant">${p}</span></c:when>
        <c:otherwise>
          <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='${tri}'/><c:param name='direction' value='${direction}'/><c:param name='page' value='${p}'/></c:url>">${p}</a>
        </c:otherwise>
      </c:choose>
    </c:forEach>
    <c:if test="${page < nbPages}">
      <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereId}'/><c:param name='tri' value='${tri}'/><c:param name='direction' value='${direction}'/><c:param name='page' value='${page + 1}'/></c:url>">Suivant »</a>
    </c:if>
  </p>
</c:if>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Saisie des notes : <c:out value="${module.code} – ${module.intitule}"/></h1>
<p><a href="<c:url value='/notes'><c:param name='module' value='${module.id}'/><c:param name='export' value='csv'/></c:url>">Télécharger la liste en CSV</a></p>
<p>Filière <strong><c:out value="${module.filiere.code}"/></strong> ·
   coefficient <strong><c:out value="${module.coefficient}"/></strong></p>

<c:if test="${not empty erreurGlobale}">
  <p class="message erreur"><c:out value="${erreurGlobale}"/></p>
</c:if>

<c:choose>
  <c:when test="${empty etudiants}">
    <p>Aucun étudiant dans cette filière.</p>
  </c:when>
  <c:otherwise>
    <form method="post" action="<c:url value='/notes'/>">
      <input type="hidden" name="module" value="${module.id}">
      <table>
        <tr><th>Matricule</th><th>Nom</th><th>Note /20</th></tr>
        <c:forEach items="${etudiants}" var="e">
          <tr>
            <td><c:out value="${e.matricule}"/></td>
            <td><c:out value="${e.nom} ${e.prenom}"/></td>
            <td>
              <input type="text" name="note_${e.id}" inputmode="decimal" size="6" autocomplete="off"
                     value="<c:out value='${empty saisies ? notes[e.id].valeur : saisies[e.id]}'/>">
              <span class="erreur-champ"><c:out value="${erreurs[e.id]}"/></span>
            </td>
          </tr>
        </c:forEach>
      </table>
      <p>Un champ vide signifie « pas encore de note » : rien n'est créé ni effacé.</p>
      <button type="submit">Enregistrer les notes</button>
      <a href="<c:url value='/notes'/>">Retour à mes modules</a>
    </form>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

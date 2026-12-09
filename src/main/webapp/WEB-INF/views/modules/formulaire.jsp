<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1><c:out value="${module.id == 0 ? 'Nouveau module' : 'Modifier un module'}"/></h1>

<form method="post" action="<c:url value='/modules'/>">
  <input type="hidden" name="action" value="enregistrer">
  <input type="hidden" name="id" value="${module.id}">

  <label>Code
    <input type="text" name="code" maxlength="10" required value="<c:out value='${module.code}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.code}"/></span>
  </label>

  <label>Intitulé
    <input type="text" name="intitule" maxlength="100" required value="<c:out value='${module.intitule}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.intitule}"/></span>
  </label>

  <label>Coefficient (1 à 6)
    <input type="number" name="coefficient" min="1" max="6" step="1" required value="<c:out value='${coefTexte}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.coefficient}"/></span>
  </label>

  <label>Filière
    <select name="filiereId" required>
      <option value="0">-- Choisir une filière --</option>
      <c:forEach items="${filieres}" var="f">
        <option value="${f.id}" ${f.id == filiereIdSel ? 'selected' : ''}>
          <c:out value="${f.code} – ${f.libelle}"/>
        </option>
      </c:forEach>
    </select>
    <span class="erreur-champ"><c:out value="${erreurs.filiereId}"/></span>
  </label>

  <label>Enseignant responsable
    <select name="enseignantId">
      <option value="0">-- Aucun enseignant assigné --</option>
      <c:forEach items="${enseignants}" var="enseignant">
        <option value="${enseignant.id}" ${enseignant.id == enseignantIdSel ? 'selected' : ''}>
          <c:out value="${enseignant.nomComplet}"/> (<c:out value="${enseignant.login}"/>)
        </option>
      </c:forEach>
    </select>
    <span class="erreur-champ"><c:out value="${erreurs.enseignantId}"/></span>
  </label>

  <button type="submit">Enregistrer</button>
  <a href="<c:url value='/modules'/>">Annuler</a>
</form>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

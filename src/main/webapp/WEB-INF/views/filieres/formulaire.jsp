<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1><c:out value="${filiere.id == 0 ? 'Nouvelle filière' : 'Modifier la filière'}"/></h1>

<form method="post" action="<c:url value='/filieres'/>">
  <input type="hidden" name="action" value="enregistrer">
  <input type="hidden" name="id" value="${filiere.id}">

  <label>Code
    <input type="text" name="code" maxlength="10" value="<c:out value='${filiere.code}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.code}"/></span>
  </label>

  <label>Libellé
    <input type="text" name="libelle" maxlength="100" value="<c:out value='${filiere.libelle}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.libelle}"/></span>
  </label>

  <button type="submit">Enregistrer</button>
  <a href="<c:url value='/filieres'/>">Annuler</a>
</form>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
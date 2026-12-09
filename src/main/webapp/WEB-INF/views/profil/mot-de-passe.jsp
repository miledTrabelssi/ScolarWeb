<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Changer le mot de passe</h1>
<form method="post" action="<c:url value='/mot-de-passe'/>">
  <label>Mot de passe actuel
    <input type="password" name="motDePasseActuel" required autocomplete="current-password">
    <span class="erreur-champ"><c:out value="${erreurs.motDePasseActuel}"/></span>
  </label>
  <label>Nouveau mot de passe (8 caractères minimum)
    <input type="password" name="nouveauMotDePasse" required minlength="8" autocomplete="new-password">
    <span class="erreur-champ"><c:out value="${erreurs.nouveauMotDePasse}"/></span>
  </label>
  <label>Confirmer le nouveau mot de passe
    <input type="password" name="confirmation" required minlength="8" autocomplete="new-password">
    <span class="erreur-champ"><c:out value="${erreurs.confirmation}"/></span>
  </label>
  <button type="submit">Modifier le mot de passe</button>
</form>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

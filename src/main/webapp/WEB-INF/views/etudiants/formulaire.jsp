<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1><c:out value="${etudiant.id == 0 ? 'Nouvel étudiant' : 'Modifier un étudiant'}"/></h1>

<form method="post" action="<c:url value='/etudiants'/>">
  <input type="hidden" name="action" value="enregistrer">
  <input type="hidden" name="id" value="${etudiant.id}">

  <label>Matricule
    <input type="text" name="matricule" maxlength="8" placeholder="ETU00042" value="<c:out value='${etudiant.matricule}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.matricule}"/></span>
  </label>

  <label>Nom
    <input type="text" name="nom" maxlength="50" value="<c:out value='${etudiant.nom}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.nom}"/></span>
  </label>

  <label>Prénom
    <input type="text" name="prenom" maxlength="50" value="<c:out value='${etudiant.prenom}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.prenom}"/></span>
  </label>

  <label>E-mail
    <input type="text" name="email" maxlength="100" value="<c:out value='${etudiant.email}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.email}"/></span>
  </label>

    <label>Date de naissance (jj/mm/aaaa)
    <input type="text" name="dateNaissance" placeholder="25/07/2004" maxlength="10"
           inputmode="numeric" value="<c:out value='${dateTexte}'/>">
    <span class="erreur-champ"><c:out value="${erreurs.dateNaissance}"/></span>
  </label>

  <label>Filière
    <select name="filiereId">
      <option value="0">-- Choisir --</option>
      <c:forEach items="${filieres}" var="f">
        <option value="${f.id}" ${f.id == filiereIdSel ? 'selected' : ''}>
          <c:out value="${f.code} – ${f.libelle}"/>
        </option>
      </c:forEach>
    </select>
    <span class="erreur-champ"><c:out value="${erreurs.filiereId}"/></span>
  </label>

  <button type="submit">Enregistrer</button>
  <a href="<c:url value='/etudiants'/>">Annuler</a>
</form>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
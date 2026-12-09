<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Tableau de bord</h1>

<h2>Étudiants par filière</h2>
<table>
  <tr><th>Code</th><th>Filière</th><th>Étudiants</th></tr>
  <c:forEach items="${etudiantsParFiliere}" var="stat">
    <tr><td><c:out value="${stat.code}"/></td><td><c:out value="${stat.libelle}"/></td>
      <td><c:out value="${stat.nombreEtudiants}"/></td></tr>
  </c:forEach>
  <c:if test="${empty etudiantsParFiliere}"><tr><td colspan="3">Aucune filière.</td></tr></c:if>
</table>

<h2>Taux de réussite par module</h2>
<p>Réussite = note supérieure ou égale à 10 parmi les notes déjà saisies.</p>
<table>
  <tr><th>Code</th><th>Module</th><th>Notes saisies</th><th>Admis</th><th>Taux</th></tr>
  <c:forEach items="${tauxParModule}" var="stat">
    <tr><td><c:out value="${stat.code}"/></td><td><c:out value="${stat.intitule}"/></td>
      <td><c:out value="${stat.nombreNotes}"/></td><td><c:out value="${stat.nombreAdmis}"/></td>
      <td><c:out value="${stat.tauxReussite}"/> %</td></tr>
  </c:forEach>
  <c:if test="${empty tauxParModule}"><tr><td colspan="5">Aucun module.</td></tr></c:if>
</table>

<h2>Cinq meilleures moyennes pondérées</h2>
<p>La moyenne est calculée sur les modules notés; les étudiants avec des notes manquantes sont inclus.</p>
<table>
  <tr><th>Rang</th><th>Matricule</th><th>Étudiant</th><th>Filière</th><th>Moyenne</th><th>Modules notés</th></tr>
  <c:forEach items="${topEtudiants}" var="etudiant" varStatus="loop">
    <tr><td><c:out value="${loop.count}"/></td><td><c:out value="${etudiant.matricule}"/></td>
      <td><c:out value="${etudiant.nom} ${etudiant.prenom}"/></td><td><c:out value="${etudiant.filiereCode}"/></td>
      <td><c:out value="${etudiant.moyenne}"/></td>
      <td><c:out value="${etudiant.nombreModulesNotes}"/> / <c:out value="${etudiant.nombreModulesFiliere}"/></td></tr>
  </c:forEach>
  <c:if test="${empty topEtudiants}"><tr><td colspan="6">Aucune note saisie.</td></tr></c:if>
</table>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

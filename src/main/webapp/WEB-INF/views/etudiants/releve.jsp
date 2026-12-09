<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Relevé de notes</h1>
<p>
  <strong><c:out value="${releve.etudiant.nom} ${releve.etudiant.prenom}"/></strong>
  · <c:out value="${releve.etudiant.matricule}"/>
  · <c:out value="${releve.etudiant.filiere.code} – ${releve.etudiant.filiere.libelle}"/>
</p>
<p><a href="<c:url value='/releve'><c:param name='etudiant' value='${releve.etudiant.id}'/><c:param name='format' value='csv'/></c:url>">Télécharger le relevé en CSV</a></p>

<table>
  <tr><th>Module</th><th>Intitulé</th><th>Coef.</th><th>Note /20</th></tr>
  <c:forEach items="${modules}" var="m">
    <c:set var="n" value="${notesParModule[m.id]}"/>
    <tr>
      <td><c:out value="${m.code}"/></td>
      <td><c:out value="${m.intitule}"/></td>
      <td><c:out value="${m.coefficient}"/></td>
      <td><c:out value="${n.valeur}" default="—"/></td>
    </tr>
  </c:forEach>
  <c:if test="${empty modules}">
    <tr><td colspan="4">Aucun module dans cette filière.</td></tr>
  </c:if>
</table>

<div class="resume">
  <p>
    <c:choose>
      <c:when test="${releve.decision == 'En cours'}">Moyenne provisoire (modules notés) :</c:when>
      <c:otherwise>Moyenne générale :</c:otherwise>
    </c:choose>
    <strong><c:out value="${releve.moyenne}" default="—"/></strong>
  </p>
  <p>Décision : <strong><c:out value="${releve.decision}"/></strong>
    <c:if test="${not empty releve.mention}"> · Mention : <strong><c:out value="${releve.mention}"/></strong></c:if>
  </p>
</div>

<p><a href="<c:url value='/etudiants'/>">Retour à la liste des étudiants</a></p>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>

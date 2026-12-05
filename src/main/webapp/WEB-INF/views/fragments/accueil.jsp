<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Bienvenue, <c:out value="${sessionScope.utilisateur.nomComplet}"/></h1>
<p>Vous êtes connecté avec le rôle
  <strong><c:out value="${sessionScope.utilisateur.role}"/></strong>.</p>

<ul>
  <li><a href="<c:url value='/etudiants'/>">Étudiants</a></li>
  <c:if test="${sessionScope.utilisateur.role == 'ADMIN'}">
    <li><a href="<c:url value='/filieres'/>">Filières</a></li>
    <li><a href="<c:url value='/modules'/>">Modules</a></li>
  </c:if>
</ul>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Bienvenue, <c:out value="${sessionScope.utilisateur.nomComplet}"/></h1>
<p>Vous êtes connecté avec le rôle
  <strong><c:out value="${sessionScope.utilisateur.role}"/></strong>.</p>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
<c:if test="${sessionScope.utilisateur.role == 'ADMIN'}">
  <ul>
    <li><a href="<c:url value='/filieres'/>">Filières</a></li>
  </ul>
</c:if>
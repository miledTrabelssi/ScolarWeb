<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<h1>Connexion</h1>

<c:if test="${not empty erreur}">
  <p class="erreur"><c:out value="${erreur}"/></p>
</c:if>

<form method="post" action="<c:url value='/login'/>">
  <label>Login
    <input type="text" name="login" value="<c:out value='${login}'/>" autofocus>
  </label>
  <label>Mot de passe
    <input type="password" name="motDePasse">
  </label>
  <button type="submit">Se connecter</button>
</form>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
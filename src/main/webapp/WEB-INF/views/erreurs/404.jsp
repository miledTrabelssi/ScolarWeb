<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>
<h1>Page introuvable (404)</h1>
<p>La ressource demandée n'existe pas.</p>
<p><a href="<c:url value='/'/>">Retour à l'accueil</a></p>
<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
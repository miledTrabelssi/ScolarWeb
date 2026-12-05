<ul>
  <li><a href="<c:url value='/etudiants'/>">Étudiants</a></li>
  <c:if test="${sessionScope.utilisateur.role == 'ADMIN'}">
    <li><a href="<c:url value='/filieres'/>">Filières</a></li>
  </c:if>
</ul>
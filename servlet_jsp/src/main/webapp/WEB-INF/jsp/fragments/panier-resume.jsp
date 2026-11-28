<%--
  Inclus avec <jsp:include> : c'est une JSP à part entière, compilée séparément,
  exécutée à chaque requête. Elle affiche le nombre d'articles du panier (session).
--%><%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
%><%@ taglib prefix="c" uri="jakarta.tags.core"
%><c:set var="nb" value="0"/><c:forEach var="ligne" items="${sessionScope.panier}"><c:set var="nb" value="${nb + ligne.value}"/></c:forEach><c:if test="${nb > 0}"><span class="pastille">${nb}</span></c:if>

<%--
  Page d'erreur déclarée dans web.xml (<error-page>).
  isErrorPage="true" donne accès à l'objet implicite « exception » (§ 3.1).
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="titre" value="Erreur ${code}"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<div class="centre">
    <h1 class="gros">${code}</h1>
    <p>
        <c:choose>
            <c:when test="${code == 403}">Accès refusé : cette action est réservée aux administrateurs.</c:when>
            <c:when test="${code == 404}">La page ou le produit demandé n'existe pas.</c:when>
            <c:otherwise>Une erreur interne est survenue.</c:otherwise>
        </c:choose>
    </p>
    <p class="note">Message : <c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
    <p><a class="bouton" href="<c:url value='/produits'/>">Retour au catalogue</a></p>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

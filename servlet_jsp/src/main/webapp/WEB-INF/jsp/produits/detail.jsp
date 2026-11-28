<%-- VUE : fiche d'un produit. Donnée reçue : ${produit} (portée requête). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="${produit.nom}"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>
<c:set var="p" value="${produit}"/>

<p class="fil"><a href="<c:url value='/produits'/>">Catalogue</a> › <c:out value="${p.nom}"/></p>

<article class="fiche">
    <span class="categorie"><c:out value="${p.categorie}"/></span>
    <h1><c:out value="${p.nom}"/></h1>
    <p><c:out value="${p.description}"/></p>
    <p class="prix"><fmt:formatNumber value="${p.prix}"/> ${applicationScope.devise}</p>
    <%@ include file="/WEB-INF/jsp/fragments/stock.jspf" %>

    <div class="boutons">
        <c:if test="${p.enStock}">
            <form method="post" action="<c:url value='/panier'/>" class="en-ligne">
                <input type="hidden" name="action" value="ajouter">
                <input type="hidden" name="id" value="${p.id}">
                <input type="hidden" name="retour" value="/produits?action=detail&id=${p.id}">
                <button>Ajouter au panier</button>
            </form>
        </c:if>

        <c:if test="${sessionScope.utilisateur.admin}">
            <a class="bouton secondaire" href="<c:url value='/produits?action=modifier&id=${p.id}'/>">Modifier</a>
            <form method="post" action="<c:url value='/produits'/>" class="en-ligne"
                  onsubmit="return confirm('Supprimer ce produit ?');">
                <input type="hidden" name="action" value="supprimer">
                <input type="hidden" name="id" value="${p.id}">
                <button class="danger">Supprimer</button>
            </form>
        </c:if>
    </div>
</article>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

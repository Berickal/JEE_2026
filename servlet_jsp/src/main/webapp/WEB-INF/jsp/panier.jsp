<%-- VUE : panier (données en SESSION). Reçoit ${lignes} et ${total}. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Panier"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Mon panier</h1>

<c:choose>
    <c:when test="${empty lignes}">
        <p class="vide">Votre panier est vide. <a href="<c:url value='/produits'/>">Voir le catalogue</a></p>
    </c:when>
    <c:otherwise>
        <table class="tableau">
            <thead><tr><th>Produit</th><th class="nombre">Prix unitaire</th><th class="nombre">Quantité</th><th class="nombre">Sous-total</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="l" items="${lignes}">
                <tr>
                    <td><c:out value="${l.produit.nom}"/></td>
                    <td class="nombre"><fmt:formatNumber value="${l.produit.prix}"/> ${applicationScope.devise}</td>
                    <td class="nombre">${l.quantite}</td>
                    <td class="nombre"><fmt:formatNumber value="${l.sousTotal}"/> ${applicationScope.devise}</td>
                    <td class="actions">
                        <form method="post" action="<c:url value='/panier'/>" class="en-ligne">
                            <input type="hidden" name="action" value="retirer">
                            <input type="hidden" name="id" value="${l.produit.id}">
                            <button class="petit secondaire">− 1</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
            <tfoot>
            <tr><th colspan="3">Total</th><th class="nombre"><fmt:formatNumber value="${total}"/> ${applicationScope.devise}</th><th></th></tr>
            </tfoot>
        </table>
        <form method="post" action="<c:url value='/panier'/>">
            <input type="hidden" name="action" value="vider">
            <button class="secondaire">Vider le panier</button>
        </form>
    </c:otherwise>
</c:choose>

<section class="encadre">
    <h2>Ma session</h2>
    <p class="note">
        Le panier est stocké <strong>côté serveur</strong> dans la session (<code>HttpSession</code>).
        Seul l'identifiant de session circule entre le navigateur et le serveur, dans le cookie
        <code>JSESSIONID</code>.
    </p>
    <table class="tableau">
        <thead><tr><th>Information</th><th>Méthode de <code>HttpSession</code></th><th>Valeur</th></tr></thead>
        <tbody>
        <tr><td>Identifiant</td><td><code>getId()</code></td><td><code>${pageContext.session.id}</code></td></tr>
        <tr><td>Création</td><td><code>getCreationTime()</code></td>
            <td><fmt:formatDate value="${sessionCreation}" pattern="dd/MM/yyyy HH:mm:ss"/></td></tr>
        <tr><td>Dernier accès</td><td><code>getLastAccessedTime()</code></td>
            <td><fmt:formatDate value="${sessionDernierAcces}" pattern="dd/MM/yyyy HH:mm:ss"/></td></tr>
        <tr><td>Expiration</td><td><code>getMaxInactiveInterval()</code></td>
            <td><fmt:formatNumber value="${pageContext.session.maxInactiveInterval / 60}" maxFractionDigits="0"/> minutes d'inactivité</td></tr>
        </tbody>
    </table>
    <p></p>
    <form method="post" action="<c:url value='/panier'/>">
        <input type="hidden" name="action" value="terminer">
        <button class="danger">Terminer la session</button>
    </form>
    <p class="note">« Terminer la session » appelle <code>invalidate()</code> : le panier disparaît
        et l'identifiant change. C'est le mécanisme utilisé pour une déconnexion.</p>
</section>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

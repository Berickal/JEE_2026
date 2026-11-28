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

<p class="note">
    Le panier est stocké <strong>côté serveur</strong> dans la session (<code>HttpSession</code>).
    Seul l'identifiant de session circule, dans le cookie <code>JSESSIONID</code>
    = <code>${pageContext.session.id}</code>. Il expire après
    <fmt:formatNumber value="${pageContext.session.maxInactiveInterval / 60}" maxFractionDigits="0"/> minutes d'inactivité.
</p>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

<%-- VUE : contenu de la requête HTTP. Reçoit ${general}, ${entetes}, ${parametres}. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Anatomie d'une requête"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Anatomie d'une requête HTTP</h1>
<p>Ce que <code>HttpServletRequest</code> permet de lire. Essayez
    <a href="<c:url value='/infos-requete?nom=Kaboré&age=21&loisir=foot&loisir=lecture'/>">avec des paramètres GET</a>
    ou le formulaire POST ci-dessous.</p>

<form method="post" action="<c:url value='/infos-requete'/>" class="formulaire en-ligne-form">
    <input name="produit" value="Souris sans fil">
    <input name="quantite" value="2">
    <button>Envoyer en POST</button>
</form>

<div class="deux-colonnes">
    <section>
        <h2>Requête et réseau</h2>
        <table class="tableau compact">
            <c:forEach var="e" items="${general}">
                <tr><td><code>${e.key}</code></td><td><c:out value="${e.value}" default="null"/></td></tr>
            </c:forEach>
        </table>

        <h2>Paramètres — <code>getParameterValues()</code></h2>
        <c:choose>
            <c:when test="${empty parametres}"><p class="vide">Aucun paramètre.</p></c:when>
            <c:otherwise>
                <table class="tableau compact">
                    <c:forEach var="e" items="${parametres}">
                        <tr><td><code><c:out value="${e.key}"/></code></td>
                            <td><c:forEach var="v" items="${e.value}" varStatus="s"><c:out value="${v}"/><c:if test="${not s.last}">, </c:if></c:forEach></td></tr>
                    </c:forEach>
                </table>
            </c:otherwise>
        </c:choose>
        <p class="note">Même résultat avec l'EL : <code>\${param.nom}</code> = « <c:out value="${param.nom}"/> »,
            <code>\${paramValues.loisir}</code> pour les valeurs multiples.</p>
    </section>

    <section>
        <h2>En-têtes — <code>getHeader()</code></h2>
        <table class="tableau compact">
            <c:forEach var="e" items="${entetes}">
                <tr><td><code><c:out value="${e.key}"/></code></td><td class="coupe"><c:out value="${e.value}"/></td></tr>
            </c:forEach>
        </table>
        <p class="note">En EL : <code>\${header['User-Agent']}</code>.</p>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

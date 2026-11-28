<%-- VUE : cycle de vie de CycleDeVieServlet. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Cycle de vie d'une servlet"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Cycle de vie d'une servlet</h1>
<p>Actualisez cette page (F5) plusieurs fois, puis ouvrez-la dans un autre navigateur.</p>

<ol class="etapes">
    <li><strong>Chargement</strong> de la classe — à la première requête (pas de <code>loadOnStartup</code>)</li>
    <li><strong>Instanciation</strong> — constructeur appelé à <code>${heureConstruction}</code> (une seule fois)</li>
    <li><strong>Initialisation</strong> — <code>init()</code> appelé à <code>${heureInit}</code> (une seule fois)</li>
    <li><strong>Service</strong> — <code>service()</code> appelé <strong>${appels}</strong> fois, une par requête</li>
    <li><strong>Destruction</strong> — <code>destroy()</code> sera appelé à l'arrêt (voir la console du serveur)</li>
</ol>

<p>Identifiant de l'instance : <code>@${instance}</code> — il ne change jamais :
    <strong>une seule instance</strong> sert toutes les requêtes.</p>

<h2>10 derniers appels</h2>
<table class="tableau compact">
    <c:forEach var="h" items="${historique}">
        <tr><td><c:out value="${h}"/></td></tr>
    </c:forEach>
</table>

<p class="note">Chaque requête est traitée dans un <strong>thread</strong> du serveur : les attributs
    d'instance de la servlet sont partagés entre threads, d'où l'usage de <code>AtomicInteger</code>
    et d'une liste synchronisée.</p>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

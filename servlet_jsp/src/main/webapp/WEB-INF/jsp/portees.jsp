<%-- VUE : les quatre portées (§ 6). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Portées des attributs"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Les portées des attributs</h1>

<table class="tableau">
    <thead><tr><th>Portée</th><th>Objet Java</th><th>Objet implicite EL</th><th>Valeur de « exemple »</th><th class="nombre">Compteur</th></tr></thead>
    <tbody>
    <tr><td><strong>request</strong></td><td><code>HttpServletRequest</code></td><td><code>requestScope</code></td>
        <td>${requestScope.exemple}</td><td class="nombre">${requestScope.compteurRequete}</td></tr>
    <tr><td><strong>session</strong></td><td><code>HttpSession</code></td><td><code>sessionScope</code></td>
        <td>${sessionScope.exemple}</td><td class="nombre">${sessionScope.compteurSession}</td></tr>
    <tr><td><strong>application</strong></td><td><code>ServletContext</code></td><td><code>applicationScope</code></td>
        <td>${applicationScope.exemple}</td><td class="nombre">${applicationScope.compteurPortees}</td></tr>
    </tbody>
</table>

<h2>Recherche sans préciser la portée</h2>
<p><code>\${exemple}</code> vaut maintenant : <strong>${exemple}</strong>
    (la portée <em>request</em> masque <em>session</em> et <em>application</em>).</p>

<%-- On ajoute un attribut de même nom en portée page : il devient prioritaire --%>
<c:set var="exemple" value="valeur PAGE" scope="page"/>
<p>Après <code>&lt;c:set var="exemple" scope="page"/&gt;</code>, <code>\${exemple}</code> vaut :
    <strong>${exemple}</strong>.</p>

<p class="note">Ordre de recherche : <strong>page → request → session → application</strong>.
    Actualisez la page : le compteur <em>request</em> reste à 1, le compteur <em>session</em>
    n'augmente que pour vous, le compteur <em>application</em> augmente pour tout le monde.</p>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

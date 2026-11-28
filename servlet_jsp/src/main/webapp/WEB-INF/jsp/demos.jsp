<%-- VUE : index des démonstrations, avec la correspondance vers les diapositives. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Démos du cours"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>Démonstrations — Partie 2</h1>

<table class="tableau">
    <thead><tr><th>Notion du cours</th><th>Où la voir</th><th>Code</th></tr></thead>
    <tbody>
    <tr><td>§ 1 — MVC « Modèle 2 »</td>
        <td><a href="<c:url value='/produits'/>">Catalogue</a></td>
        <td><code>ProduitServlet</code> → <code>ProduitService</code> → <code>liste.jsp</code></td></tr>
    <tr><td>§ 2.2 — Requête et réponse HTTP</td>
        <td><a href="<c:url value='/infos-requete?nom=Kaboré&age=21'/>">Anatomie d'une requête</a></td>
        <td><code>InfosRequeteServlet</code></td></tr>
    <tr><td>§ 2.3 — Cycle de vie</td>
        <td><a href="<c:url value='/cycle-de-vie'/>">Cycle de vie</a></td>
        <td><code>CycleDeVieServlet</code></td></tr>
    <tr><td>§ 2.4 — Servlet minimale avec PrintWriter</td>
        <td><a href="<c:url value='/hello?nom=Awa'/>">/hello</a></td>
        <td><code>HelloServlet</code></td></tr>
    <tr><td>§ 2.4 — Forward / redirect, Post/Redirect/Get</td>
        <td>Créer un produit avec une erreur, puis sans erreur (compte admin)</td>
        <td><code>ProduitServlet.doPost()</code></td></tr>
    <tr><td>§ 2.5 — web.xml, init-param, load-on-startup</td>
        <td>Message <code>init()</code> dans la console au démarrage</td>
        <td><code>WEB-INF/web.xml</code></td></tr>
    <tr><td>§ 2.6 — PUT, DELETE, HEAD, OPTIONS</td>
        <td><a href="<c:url value='/api/produits'/>">/api/produits</a> (+ curl, voir README)</td>
        <td><code>ApiProduitServlet</code></td></tr>
    <tr><td>§ 3.1–3.2 — Directives page, taglib, include</td>
        <td>Toutes les pages</td>
        <td><code>fragments/entete.jspf</code></td></tr>
    <tr><td>§ 3.3 — Scripting (à éviter)</td>
        <td><a href="<c:url value='/demo/scripting'/>">Scriptlets vs EL + JSTL</a></td>
        <td><code>demo/scripting.jsp</code></td></tr>
    <tr><td>§ 3.4–3.5 — EL et JSTL</td>
        <td><a href="<c:url value='/produits'/>">Catalogue</a>, <a href="<c:url value='/panier'/>">panier</a></td>
        <td><code>c:forEach</code>, <code>c:choose</code>, <code>c:out</code>, <code>c:url</code></td></tr>
    <tr><td>§ 4 — Cookies</td>
        <td>Bascule Tableau / Cartes, « Se souvenir de moi »</td>
        <td><code>PreferencesServlet</code>, <code>ConnexionServlet</code></td></tr>
    <tr><td>§ 5 — Sessions</td>
        <td><a href="<c:url value='/connexion'/>">Connexion</a>, <a href="<c:url value='/panier'/>">panier</a></td>
        <td><code>ConnexionServlet</code>, <code>PanierServlet</code></td></tr>
    <tr><td>§ 6 — Portées</td>
        <td><a href="<c:url value='/portees'/>">Les 4 portées</a></td>
        <td><code>PorteesServlet</code></td></tr>
    </tbody>
</table>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

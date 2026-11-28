<%-- VUE : connexion. Reçoit ${login} (pré-rempli depuis le cookie) et ${erreur}. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Connexion"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<div class="centre">
    <h1>Connexion</h1>
    <c:if test="${not empty erreur}"><p class="alerte">${erreur}</p></c:if>

    <form method="post" action="<c:url value='/connexion'/>" class="formulaire">
        <label>Identifiant
            <input name="login" value="<c:out value='${login}'/>" autocomplete="username" required>
        </label>
        <label>Mot de passe
            <input type="password" name="motDePasse" autocomplete="current-password" required>
        </label>
        <label class="case">
            <input type="checkbox" name="seSouvenir" ${not empty cookie.dernierLogin ? 'checked' : ''}>
            Se souvenir de mon identifiant (cookie de 30 jours)
        </label>
        <button>Se connecter</button>
    </form>

    <div class="encadre">
        <strong>Comptes de démonstration</strong>
        <ul>
            <li><code>admin</code> / <code>admin123</code> — peut créer, modifier, supprimer</li>
            <li><code>awa</code> / <code>client123</code> — consultation et panier seulement</li>
        </ul>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

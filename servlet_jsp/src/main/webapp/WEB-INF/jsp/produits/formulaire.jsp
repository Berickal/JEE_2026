<%--
  VUE : formulaire de création / modification.
  Reçoit : ${produit} (valeurs à afficher), ${categories}, et éventuellement ${erreurs}
  (Map nom du champ → message) quand le contrôleur a fait un FORWARD après une erreur.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="creation" value="${produit.id == 0}"/>
<c:set var="titre" value="${creation ? 'Nouveau produit' : 'Modifier un produit'}"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<h1>${titre}</h1>

<c:if test="${not empty erreurs}">
    <p class="alerte">Le formulaire contient ${erreurs.size()} erreur(s). Corrigez les champs en rouge.</p>
</c:if>

<form method="post" action="<c:url value='/produits'/>" class="formulaire" novalidate>
    <input type="hidden" name="action" value="enregistrer">
    <input type="hidden" name="id" value="${produit.id}">

    <label>Nom *
        <%-- c:out échappe le HTML : protège contre l'injection de code (XSS) --%>
        <input name="nom" value="<c:out value='${produit.nom}'/>" class="${not empty erreurs.nom ? 'invalide' : ''}">
        <c:if test="${not empty erreurs.nom}"><span class="erreur">${erreurs.nom}</span></c:if>
    </label>

    <label>Description
        <textarea name="description" rows="3"><c:out value="${produit.description}"/></textarea>
    </label>

    <label>Catégorie
        <select name="categorie">
            <c:forEach var="cat" items="${categories}">
                <option value="${cat}" ${cat == produit.categorie ? 'selected' : ''}>${cat}</option>
            </c:forEach>
        </select>
    </label>

    <div class="ligne">
        <label>Prix (${applicationScope.devise}) *
            <input name="prix" inputmode="numeric" value="${produit.prix}" class="${not empty erreurs.prix ? 'invalide' : ''}">
            <c:if test="${not empty erreurs.prix}"><span class="erreur">${erreurs.prix}</span></c:if>
        </label>
        <label>Stock *
            <input name="stock" inputmode="numeric" value="${produit.stock}" class="${not empty erreurs.stock ? 'invalide' : ''}">
            <c:if test="${not empty erreurs.stock}"><span class="erreur">${erreurs.stock}</span></c:if>
        </label>
    </div>

    <div class="boutons">
        <button>${creation ? 'Créer' : 'Enregistrer'}</button>
        <a href="<c:url value='/produits'/>">Annuler</a>
    </div>
</form>

<p class="note">
    En cas d'erreur, la servlet fait un <strong>forward</strong> vers ce formulaire (la saisie est
    conservée). En cas de succès, elle fait un <strong>redirect</strong> (Post/Redirect/Get) :
    actualiser la page suivante ne recrée pas le produit.
</p>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

<%--
  VUE (MVC) : liste des produits.
  Données reçues du contrôleur ProduitServlet (portée requête) :
    produits, q, stockParCategorie
  Aucune ligne de Java ici : uniquement EL ${...} et balises JSTL (§ 3.4, 3.5).
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Catalogue"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<%-- Préférence lue dans un COOKIE avec l'objet implicite EL « cookie » (§ 4) --%>
<c:set var="affichage" value="${empty cookie.affichage ? 'tableau' : cookie.affichage.value}"/>

<div class="titre-page">
    <h1>Catalogue des produits</h1>
    <c:if test="${sessionScope.utilisateur.admin}">
        <a class="bouton" href="<c:url value='/produits?action=nouveau'/>">+ Nouveau produit</a>
    </c:if>
</div>

<div class="outils">
    <%-- Formulaire GET : les paramètres apparaissent dans l'URL (/produits?q=souris) --%>
    <form method="get" action="<c:url value='/produits'/>" class="recherche">
        <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher un produit…">
        <button>Rechercher</button>
        <c:if test="${not empty q}">
            <a href="<c:url value='/produits'/>">Effacer</a>
        </c:if>
    </form>

    <%-- Formulaire POST : modifie un état (le cookie de préférence) --%>
    <form method="post" action="<c:url value='/preferences'/>" class="bascule">
        Affichage :
        <button name="affichage" value="tableau" class="${affichage == 'tableau' ? 'actif' : ''}">Tableau</button>
        <button name="affichage" value="cartes" class="${affichage == 'cartes' ? 'actif' : ''}">Cartes</button>
    </form>
</div>

<c:choose>
    <%-- c:if / c:choose : conditions ; empty teste null, chaîne vide ou collection vide --%>
    <c:when test="${empty produits}">
        <p class="vide">Aucun produit<c:if test="${not empty q}"> ne correspond à « <c:out value="${q}"/> »</c:if>.</p>
    </c:when>

    <c:when test="${affichage == 'cartes'}">
        <div class="cartes">
            <c:forEach var="p" items="${produits}">
                <article class="carte">
                    <span class="categorie"><c:out value="${p.categorie}"/></span>
                    <h2><a href="<c:url value='/produits'><c:param name='action' value='detail'/><c:param name='id' value='${p.id}'/></c:url>"><c:out value="${p.nom}"/></a></h2>
                    <p><c:out value="${p.description}"/></p>
                    <p class="prix"><fmt:formatNumber value="${p.prix}"/> ${applicationScope.devise}</p>
                    <%@ include file="/WEB-INF/jsp/fragments/stock.jspf" %>
                    <%@ include file="/WEB-INF/jsp/fragments/bouton-panier.jspf" %>
                </article>
            </c:forEach>
        </div>
    </c:when>

    <c:otherwise>
        <table class="tableau">
            <thead>
            <tr><th>#</th><th>Produit</th><th>Catégorie</th><th class="nombre">Prix</th><th>Stock</th><th></th></tr>
            </thead>
            <tbody>
            <%-- varStatus donne accès à l'index, au premier/dernier élément... --%>
            <c:forEach var="p" items="${produits}" varStatus="etat">
                <tr>
                    <td>${etat.count}</td>
                    <td>
                        <%-- c:url + c:param : encode les paramètres et ajoute le contexte --%>
                        <a href="<c:url value='/produits'><c:param name='action' value='detail'/><c:param name='id' value='${p.id}'/></c:url>">
                            <c:out value="${p.nom}"/></a>
                    </td>
                    <td><c:out value="${p.categorie}"/></td>
                    <td class="nombre"><fmt:formatNumber value="${p.prix}"/> ${applicationScope.devise}</td>
                    <td><%@ include file="/WEB-INF/jsp/fragments/stock.jspf" %></td>
                    <td class="actions">
                        <%@ include file="/WEB-INF/jsp/fragments/bouton-panier.jspf" %>
                        <c:if test="${sessionScope.utilisateur.admin}">
                            <a href="<c:url value='/produits?action=modifier&id=${p.id}'/>">Modifier</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<section class="encadre">
    <h2>Stock par catégorie</h2>
    <%-- c:forEach sur une Map : chaque élément a .key et .value --%>
    <ul class="stats">
        <c:forEach var="entree" items="${stockParCategorie}">
            <li><strong>${entree.value}</strong> <c:out value="${entree.key}"/></li>
        </c:forEach>
    </ul>
    <p class="note">
        Cette page a été affichée <strong>${applicationScope.compteurVisites}</strong> fois
        par l'ensemble des visiteurs (attribut en portée <em>application</em>).
    </p>
</section>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

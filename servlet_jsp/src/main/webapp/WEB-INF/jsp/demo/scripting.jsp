<%--
  Démo § 3.3 : les balises de scripting, puis leur équivalent EL + JSTL.
  Les scriptlets fonctionnent encore mais mélangent Java et HTML :
  NE PAS les utiliser dans un vrai projet.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.List, java.time.LocalDate, bf.uvbf.produits.model.Produit" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titre" value="Scriptlets vs EL + JSTL"/>
<%@ include file="/WEB-INF/jsp/fragments/entete.jspf" %>

<%-- Déclaration : attribut de la servlet générée, PARTAGÉ par tous les utilisateurs et threads ! --%>
<%! private int compteur = 0; %>

<h1>Scriptlets vs EL + JSTL</h1>

<div class="deux-colonnes">
    <section>
        <h2>Ancienne manière (scripting)</h2>
        <p>Date : <%= LocalDate.now() %></p>
        <ul>
        <%
            @SuppressWarnings("unchecked")
            List<Produit> produits = (List<Produit>) request.getAttribute("produits");
            for (Produit p : produits) {
                if (p.getStock() > 0) {
        %>
            <li><%= p.getNom() %> : <%= p.getPrix() %> FCFA</li>
        <%
                }
            }
        %>
        </ul>
        <p>Visites (déclaration <code>&lt;%! %&gt;</code>, non thread-safe) : <%= ++compteur %></p>
        <p class="alerte">Problèmes : Java et HTML mélangés, <code>p.getNom()</code> n'est pas
            échappé (faille XSS), compteur non synchronisé.</p>
    </section>

    <section>
        <h2>Bonne pratique (EL + JSTL)</h2>
        <jsp:useBean id="aujourdhui" class="java.util.Date"/>
        <p>Date : <fmt:formatDate value="${aujourdhui}" pattern="yyyy-MM-dd"/></p>
        <ul>
            <c:forEach var="p" items="${produits}">
                <c:if test="${p.stock > 0}">
                    <li><c:out value="${p.nom}"/> : <fmt:formatNumber value="${p.prix}"/> FCFA</li>
                </c:if>
            </c:forEach>
        </ul>
        <p>Visites : <code>\${applicationScope.compteurVisites}</code> = ${applicationScope.compteurVisites}
            (compteur thread-safe géré par la servlet).</p>
        <p class="succes">La JSP ne contient que de la présentation ; la logique reste dans la servlet.</p>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/pied.jspf" %>

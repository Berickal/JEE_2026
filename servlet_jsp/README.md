# Gestion de produits — Servlets et JSP

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-11-F7941E)
![Servlet](https://img.shields.io/badge/Servlet-6.1-0B6FB8)
![JSP](https://img.shields.io/badge/JSP-4.0-0B6FB8)
![JSTL](https://img.shields.io/badge/JSTL-3.0-0B6FB8)
![Maven](https://img.shields.io/badge/Maven-3.9.9-C71A36?logo=apachemaven&logoColor=white)
![Jetty](https://img.shields.io/badge/Jetty-12.1-FC390E)
![Cours](https://img.shields.io/badge/Cours%20JEE-Partie%202-1F3A68)
![Langue](https://img.shields.io/badge/langue-fran%C3%A7ais-lightgrey)

Projet d'illustration de la **Partie 2 du cours JEE (UVBF)** : une petite plateforme de
gestion de produits construite uniquement avec des **Servlets**, des **JSP**, l'**EL** et la **JSTL**
(Jakarta EE 11, sans framework).

## Lancer l'application

Prérequis : **JDK 21**. Maven n'a pas besoin d'être installé : le projet contient le
*Maven Wrapper* (`mvnw`).

```bash
./mvnw jetty:run
```

Sous Windows : `mvnw.cmd jetty:run`

Puis ouvrir <http://localhost:8080/gestion-produits/>.
Si le port 8080 est déjà utilisé : `./mvnw jetty:run -Djetty.port=8081`.

Le serveur Jetty est embarqué (plugin Maven) : rien à installer. Les modifications de JSP sont
prises en compte immédiatement ; les classes Java sont recompilées et l'application redéployée
automatiquement (scan toutes les 2 s) — observez alors `destroy()` puis `init()` dans la console.

Pour un vrai serveur d'applications (GlassFish 8, Payara, WildFly, Open Liberty…) :

```bash
./mvnw package          # produit target/gestion-produits.war
```

puis déployer le fichier WAR.

### Comptes de démonstration

| Identifiant | Mot de passe | Droits |
|---|---|---|
| `admin` | `admin123` | créer, modifier, supprimer des produits |
| `awa` | `client123` | consulter, utiliser le panier |

Les données sont en mémoire : elles sont réinitialisées à chaque redémarrage
(la persistance en base sera vue en Partie 5 avec JPA).

## Description des concepts

Chaque section ci-dessous correspond à un point de la Partie 2 du cours. Cliquez sur un titre
pour l'ouvrir : on y trouve une courte explication, la page à ouvrir, les fichiers concernés et
ce qu'il faut observer. La page **« Démos du cours »** (`/demos`) de l'application donne les
mêmes liens.

> Les chemins Java sont relatifs à `src/main/java/bf/uvbf/produits/`, les JSP à
> `src/main/webapp/WEB-INF/jsp/`.

<details>
<summary><strong>§ 1 — Architecture MVC « Modèle 2 »</strong></summary>

<br>

Toute requête arrive sur une **servlet (contrôleur)** : elle lit les paramètres, appelle le
**modèle** (classes Java sans lien avec HTTP), place le résultat dans un attribut de requête puis
fait un *forward* vers une **JSP (vue)** qui ne fait qu'afficher. Les JSP sont rangées sous
`WEB-INF/` : le navigateur ne peut pas les appeler directement, il passe forcément par le
contrôleur.

| | |
|---|---|
| **Page** | `/produits` |
| **Modèle** | `model/Produit.java` (JavaBean), `model/ProduitService.java` (logique métier, validation) |
| **Contrôleur** | `web/ProduitServlet.java` — un paramètre `action` choisit le traitement (`liste`, `detail`, `nouveau`, `modifier`, `enregistrer`, `supprimer`) |
| **Vues** | `produits/liste.jsp`, `produits/detail.jsp`, `produits/formulaire.jsp` |
| **Utilitaire** | `web/Vues.java` : `afficher()` (forward), `rediriger()`, `flash()` |

**À observer :** essayez d'ouvrir `/WEB-INF/jsp/produits/liste.jsp` dans le navigateur → 404.

</details>

<details>
<summary><strong>§ 2.2 — Requête et réponse HTTP</strong></summary>

<br>

`HttpServletRequest` donne accès à tout ce que le navigateur a envoyé : méthode, URI, chemin de
contexte, paramètres, en-têtes, cookies, adresse du client. `HttpServletResponse` permet de
choisir le code de statut, le type de contenu et d'écrire le corps.

| | |
|---|---|
| **Page** | `/infos-requete?nom=Kaboré` (envoyez aussi le formulaire de la page en POST) |
| **Fichiers** | `web/InfosRequeteServlet.java`, `infos-requete.jsp` |
| **Méthodes vues** | `getMethod()`, `getRequestURI()`, `getContextPath()`, `getServletPath()`, `getQueryString()`, `getParameterMap()`, `getHeaderNames()`, `getRemoteAddr()` |

**À observer :** en GET les paramètres sont dans l'URL (`getQueryString()`), en POST ils sont dans
le corps ; les accents sont corrects grâce à `<request-character-encoding>` dans `web.xml`.

</details>

<details>
<summary><strong>§ 2.3 — Cycle de vie d'une servlet</strong></summary>

<br>

Le conteneur crée **une seule instance** de chaque servlet : constructeur puis `init()` une fois,
puis `service()` à chaque requête (chacune dans un thread différent), et `destroy()` à l'arrêt ou
au redéploiement. Les attributs d'instance sont donc partagés entre tous les utilisateurs et
doivent être *thread-safe*.

| | |
|---|---|
| **Page** | `/cycle-de-vie` |
| **Fichiers** | `web/CycleDeVieServlet.java` (constructeur, `init`, `service`, `destroy` redéfinis), `cycle-de-vie.jsp` |
| **Notions liées** | `AtomicInteger` et liste synchronisée pour le compteur partagé |

**À observer :** rechargez plusieurs fois → l'heure du constructeur et de `init()` ne change pas,
le compteur augmente, le nom du thread change. Ouvrez un 2ᵉ navigateur : même compteur. Modifiez
une classe Java pendant que Jetty tourne : la console affiche `destroy()` puis `init()`.

</details>

<details>
<summary><strong>§ 2.4 — Écrire une servlet, lire la requête, forward et redirect</strong></summary>

<br>

**Servlet minimale.** `HelloServlet` écrit directement le HTML avec un `PrintWriter`, comme sur la
diapositive. Elle montre aussi pourquoi on préfère une JSP : il faut échapper soi-même les
caractères spéciaux pour éviter l'injection de HTML (XSS).

**Forward ou redirect.** Dans `ProduitServlet.doPost()` :

- formulaire **invalide** → `forward` vers le formulaire avec le statut 400 : même requête, les
  valeurs saisies et les messages d'erreur sont conservés, l'URL ne change pas ;
- formulaire **valide** → `sendRedirect` vers la fiche du produit (**Post/Redirect/Get**) : le navigateur fait
  une nouvelle requête GET, un F5 ne renvoie pas le formulaire. Le message « Produit … créé. »
  survit à la redirection grâce à un *message flash* stocké en session.

| | |
|---|---|
| **Pages** | `/hello?nom=Awa`, « Nouveau produit » (compte `admin`) |
| **Fichiers** | `web/HelloServlet.java`, `web/ProduitServlet.java`, `web/Vues.java`, `produits/formulaire.jsp` |
| **Méthodes vues** | `getParameter()`, `getRequestDispatcher().forward()`, `sendRedirect()`, `setStatus()`, `sendError()` |

**À observer :** envoyez le formulaire vide → l'URL reste `/produits` ; envoyez-le rempli → l'URL
devient `/produits?action=detail&id=…`. Essayez `/hello?nom=<b>Awa</b>` : la balise s'affiche en texte.

</details>

<details>
<summary><strong>§ 2.5 — Configuration : <code>web.xml</code> et annotations</strong></summary>

<br>

Une servlet peut être déclarée par l'annotation `@WebServlet` ou dans le descripteur
`WEB-INF/web.xml`. Le projet utilise les deux : `ProduitServlet` est déclarée en XML avec des
paramètres d'initialisation et `load-on-startup`, toutes les autres utilisent l'annotation.

| | |
|---|---|
| **Fichiers** | `src/main/webapp/WEB-INF/web.xml`, `web/ProduitServlet.java` (méthode `init()`) |
| **Éléments de `web.xml`** | `<servlet>`, `<servlet-mapping>`, `<init-param>` (`devise`, `donnees-demo`), `<load-on-startup>`, `<session-config>`, `<jsp-config>`, `<welcome-file-list>`, `<error-page>` |
| **Méthodes vues** | `getInitParameter()`, `getServletContext().setAttribute()` |

**À observer :** au démarrage, la console affiche le message de `ProduitServlet.init()` **avant**
toute requête (effet de `load-on-startup`). `CycleDeVieServlet`, elle, n'est créée qu'à sa
première requête. Changez `devise` en `F CFA` dans `web.xml` et relancez.

</details>

<details>
<summary><strong>§ 2.6 — Autres méthodes HTTP : <code>doPut</code>, <code>doDelete</code>, HEAD, OPTIONS</strong></summary>

<br>

Une petite API JSON montre `doPut()` et `doDelete()` (que les formulaires HTML ne savent pas
envoyer) et le bon usage des codes de statut. HEAD et OPTIONS sont gérés automatiquement par
`HttpServlet`.

| Méthode | URL | Statut |
|---|---|---|
| GET | `/api/produits`, `/api/produits/1` | 200, ou 404 si inconnu |
| POST | `/api/produits` | 201 + en-tête `Location` |
| PUT | `/api/produits/1?stock=10&prix=7000` | 200 |
| DELETE | `/api/produits/1` | 204 |
| sans connexion / compte client | modification | 401 / 403 |

| | |
|---|---|
| **Fichier** | `web/ApiProduitServlet.java` (mapping `/api/produits/*`, lecture de `getPathInfo()`) |
| **Tester** | voir [Tester l'API avec curl](#tester-lapi-avec-curl) |

</details>

<details>
<summary><strong>§ 3.1 — Directives JSP et page d'erreur</strong></summary>

<br>

Chaque JSP commence par la directive `page` (type de contenu, encodage) ; l'en-tête commun déclare
les bibliothèques JSTL avec la directive `taglib`. La page d'erreur utilise
`isErrorPage="true"`, qui donne accès à l'objet implicite `exception` ; elle est branchée sur les
codes 403, 404 et 500 dans `web.xml`.

| | |
|---|---|
| **Page** | `/produits?action=detail&id=99` (404), « Nouveau produit » avec le compte `awa` (403) |
| **Fichiers** | `erreur.jsp`, `fragments/entete.jspf` (directives `taglib`), `web.xml` (`<error-page>`) |

</details>

<details>
<summary><strong>§ 3.2 — Inclusion : directive <code>include</code> et action <code>&lt;jsp:include&gt;</code></strong></summary>

<br>

- **Directive** `<%@ include file="..." %>` : le texte du fragment est copié dans la page **à la
  compilation**. Utilisée pour l'en-tête, le pied de page et les petits badges (`.jspf`).
- **Action** `<jsp:include page="..."/>` : la page incluse est une JSP à part, exécutée **à chaque
  requête**. Utilisée pour le résumé du panier dans la barre de navigation.

| | |
|---|---|
| **Page** | toutes (en-tête, pied, badge « Panier ») ; catalogue pour les badges de stock |
| **Fichiers** | `fragments/entete.jspf`, `fragments/pied.jspf`, `fragments/stock.jspf`, `fragments/bouton-panier.jspf` (directive) ; `fragments/panier-resume.jsp` (action) |

**À observer :** les `.jspf` n'ont pas de directive `page` : leur encodage est déclaré dans
`<jsp-config>` de `web.xml`, sinon les accents sont cassés.

</details>

<details>
<summary><strong>§ 3.3 — Éléments de script (à éviter)</strong></summary>

<br>

La même liste de produits est affichée deux fois : une fois avec des scriptlets `<% %>` et des
expressions `<%= %>`, une fois avec EL + JSTL. La comparaison montre pourquoi on évite le code Java
dans les JSP : lisibilité, pas d'échappement automatique, mélange des rôles.

| | |
|---|---|
| **Page** | `/demo/scripting` |
| **Fichiers** | `web/DemoScriptingServlet.java`, `demo/scripting.jsp` |

</details>

<details>
<summary><strong>§ 3.4 — Expression Language (EL)</strong></summary>

<br>

L'EL lit les attributs et les propriétés des JavaBeans sans code Java : `${produit.nom}` appelle
`getNom()`, `${produit.enStock}` appelle `isEnStock()`. Elle donne aussi accès aux objets
implicites.

| Exemple | Où |
|---|---|
| `${produit.prix}`, `${ligne.sousTotal}` | catalogue, panier |
| `${param.q}` | champ de recherche du catalogue |
| `${cookie.affichage.value}` | choix tableau / cartes |
| `${sessionScope.utilisateur.nomComplet}` | barre de navigation |
| `${pageContext.session.id}` | identifiant de session affiché sur le panier |
| `${empty erreurs}`, `${not utilisateur.admin}` | formulaire, boutons admin |

</details>

<details>
<summary><strong>§ 3.5 — JSTL (core et fmt)</strong></summary>

<br>

Les boucles, conditions et le formatage passent par les balises JSTL plutôt que par du Java.

| Balise | Usage dans le projet |
|---|---|
| `c:forEach` | lignes du catalogue, du panier, des en-têtes HTTP |
| `c:if`, `c:choose` / `c:when` / `c:otherwise` | boutons admin, rupture de stock, vue tableau ou cartes |
| `c:out` | affichage échappé des données saisies |
| `c:url` + `c:param` | construction des liens avec paramètres encodés |
| `c:set`, `c:remove` | variables de page, suppression du message flash |
| `c:redirect` | `index.jsp` → `/produits` |
| `fmt:setLocale`, `fmt:formatNumber` | prix au format français (`12 500 FCFA`) |

| | |
|---|---|
| **Fichiers** | `produits/liste.jsp`, `panier.jsp`, `fragments/entete.jspf`, `index.jsp` |

</details>

<details>
<summary><strong>§ 4 — Cookies</strong></summary>

<br>

Un cookie est stocké **chez le client** et renvoyé à chaque requête. Deux usages :

- **Préférence d'affichage** : le bouton « Tableau / Cartes » crée le cookie `affichage`
  (durée 1 an) ; le catalogue le lit avec `${cookie.affichage.value}`.
- **« Se souvenir de moi »** : à la connexion, le cookie `dernierLogin` (30 jours, `HttpOnly`)
  pré-remplit l'identifiant ; décocher la case le supprime avec `setMaxAge(0)`.

| | |
|---|---|
| **Pages** | catalogue (bascule), `/connexion` |
| **Fichiers** | `web/PreferencesServlet.java`, `web/ConnexionServlet.java`, `produits/liste.jsp`, `connexion.jsp` |
| **Méthodes vues** | `new Cookie()`, `setMaxAge()`, `setPath()`, `setHttpOnly()`, `resp.addCookie()`, `req.getCookies()` |

**À observer :** dans les outils de développement du navigateur (onglet *Application* /
*Stockage*), regardez les cookies apparaître, leur date d'expiration et l'option `HttpOnly`.

</details>

<details>
<summary><strong>§ 5 — Sessions</strong></summary>

<br>

La session est stockée **sur le serveur** ; le navigateur ne garde que son identifiant
(cookie `JSESSIONID`). Elle contient l'utilisateur connecté et le panier.

| Étape | Code |
|---|---|
| Connexion | `getSession()`, `changeSessionId()` (contre la fixation de session), `setAttribute("utilisateur", …)`, `setMaxInactiveInterval(20 min)` |
| Contrôle d'accès | `getSession(false)` puis lecture de l'attribut : redirection vers `/connexion` ou erreur 403 |
| Panier | `Map<Long,Integer>` en session : ajouter, retirer, vider |
| Déconnexion | `invalidate()` (en POST) |
| Configuration | `<session-config>` de `web.xml` : 30 min, cookie `HttpOnly`, suivi par cookie uniquement |

| | |
|---|---|
| **Pages** | `/connexion`, `/panier` |
| **Fichiers** | `web/ConnexionServlet.java`, `web/DeconnexionServlet.java`, `web/PanierServlet.java`, `web/Vues.java`, `model/Utilisateur.java`, `model/LignePanier.java`, `panier.jsp` |

**À observer :** la valeur de `JSESSIONID` change au moment de la connexion ; le panier est propre
à chaque navigateur ; après déconnexion, il est vide.

> La connexion est écrite à la main pour montrer le mécanisme des sessions (mots de passe en
> clair, comptes en dur). La sécurité réelle d'une application Jakarta EE est vue en Partie 7.

</details>

<details>
<summary><strong>§ 6 — Portées des attributs</strong></summary>

<br>

Un attribut peut vivre dans quatre portées : **page**, **requête**, **session** et
**application**. La servlet place le même nom `exemple` dans les portées requête, session et
application ; la page montre que `${exemple}` (sans préciser la portée) cherche dans l'ordre
page → requête → session → application et trouve donc la valeur de la requête. Trois compteurs montrent la durée de vie de chacune.

| Portée | Objet Java | Durée de vie | Compteur |
|---|---|---|---|
| page | `pageContext` | l'exécution de la JSP | (non affiché) |
| requête | `HttpServletRequest` | une requête (forward compris) | toujours 1 |
| session | `HttpSession` | un utilisateur / navigateur | augmente pour ce navigateur |
| application | `ServletContext` | toute l'application | augmente pour tous |

| | |
|---|---|
| **Page** | `/portees` |
| **Fichiers** | `web/PorteesServlet.java`, `portees.jsp` |

**À observer :** rechargez, puis ouvrez la page dans une fenêtre privée : seul le compteur
application continue depuis sa valeur précédente.

</details>

## Structure

```
src/main/java/bf/uvbf/produits/
├── model/                    MODÈLE : JavaBeans + logique métier
│   ├── Produit.java
│   ├── LignePanier.java
│   ├── Utilisateur.java
│   └── ProduitService.java   stockage en mémoire, validation
└── web/                      CONTRÔLEURS : servlets
    ├── ProduitServlet.java   déclarée dans web.xml
    ├── ConnexionServlet.java / DeconnexionServlet.java
    ├── PanierServlet.java / PreferencesServlet.java
    ├── ApiProduitServlet.java
    ├── InfosRequeteServlet.java / CycleDeVieServlet.java / PorteesServlet.java
    ├── HelloServlet.java / DemoScriptingServlet.java / DemosServlet.java
    └── Vues.java             forward / redirect / message flash
src/main/webapp/
├── index.jsp                 redirige vers /produits
├── resources/css/style.css   ressources publiques
└── WEB-INF/                  non accessible depuis le navigateur
    ├── web.xml
    └── jsp/                  VUES
        ├── fragments/        en-tête, pied, badges (inclus)
        ├── produits/         liste, détail, formulaire
        └── ...
```

## Tester l'API avec curl

Les formulaires HTML ne savent envoyer que GET et POST : pour PUT et DELETE, on utilise curl
(ou Postman). Les modifications exigent une session administrateur : on se connecte d'abord en
gardant le cookie `JSESSIONID` dans un fichier.

```bash
B=http://localhost:8080/gestion-produits

curl $B/api/produits                     # 200 : liste JSON
curl $B/api/produits/1                   # 200 : un produit
curl -i $B/api/produits/99               # 404
curl -i -X OPTIONS $B/api/produits       # en-tête Allow (géré par HttpServlet)
curl -X DELETE $B/api/produits/1         # 401 : non connecté

# Connexion : le cookie de session est stocké dans cookies.txt
curl -c cookies.txt -d login=admin -d motDePasse=admin123 $B/connexion

curl -b cookies.txt -i -d nom=Webcam -d prix=20000 -d stock=5 -d categorie=Accessoires $B/api/produits   # 201 + Location
curl -b cookies.txt -X PUT "$B/api/produits/1?stock=10&prix=7000"                                         # 200
curl -b cookies.txt -i -X DELETE $B/api/produits/1                                                         # 204
```

## Exercices proposés

1. Ajouter un champ `reference` au produit (formulaire, validation, affichage).
2. Trier le catalogue par prix ou par nom selon un paramètre `?tri=` (lu dans la servlet).
3. Mémoriser dans un cookie les 3 derniers produits consultés et les afficher sur le catalogue.
4. Afficher dans l'en-tête le nombre d'utilisateurs connectés (portée application).
5. Ajouter une servlet `/commande` qui valide le panier : diminue les stocks puis vide la session.

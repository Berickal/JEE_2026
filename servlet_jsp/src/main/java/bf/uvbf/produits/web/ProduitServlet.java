package bf.uvbf.produits.web;

import bf.uvbf.produits.model.Produit;
import bf.uvbf.produits.model.ProduitService;
import bf.uvbf.produits.model.Utilisateur;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * CONTRÔLEUR principal (MVC) : catalogue des produits.
 *
 * Cette servlet n'a PAS d'annotation @WebServlet : elle est déclarée dans
 * WEB-INF/web.xml (§ 2.5) avec deux paramètres d'initialisation et
 * <load-on-startup>1</load-on-startup> pour être créée au démarrage.
 *
 *   GET  /produits                     → liste (recherche : ?q=...)
 *   GET  /produits?action=detail&id=3  → fiche produit
 *   GET  /produits?action=nouveau      → formulaire de création   (admin)
 *   GET  /produits?action=modifier&id= → formulaire de modification (admin)
 *   POST /produits  action=enregistrer → création / modification   (admin)
 *   POST /produits  action=supprimer   → suppression               (admin)
 */
public class ProduitServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProduitService service;

    /**
     * Appelée UNE SEULE FOIS par le conteneur, après l'instanciation (§ 2.3.3).
     * On y prépare les ressources partagées.
     */
    @Override
    public void init() throws ServletException {
        String devise = getInitParameter("devise");                 // <init-param> du web.xml
        boolean demo = Boolean.parseBoolean(getInitParameter("donnees-demo"));

        service = new ProduitService();
        if (demo) {
            service.chargerDonneesDemo();
        }

        // Portée APPLICATION (ServletContext) : partagée par toutes les servlets
        // et toutes les JSP, pour tous les utilisateurs (§ 6).
        ServletContext ctx = getServletContext();
        ctx.setAttribute(Vues.SERVICE, service);
        ctx.setAttribute("devise", devise);
        ctx.setAttribute("compteurVisites", new AtomicLong());

        log("init() — " + service.nombre() + " produits chargés, devise = " + devise);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "liste";

        switch (action) {
            case "detail" -> detail(req, resp);
            case "nouveau" -> {
                if (!estAdmin(req, resp)) return;
                req.setAttribute("produit", new Produit());
                formulaire(req, resp);
            }
            case "modifier" -> {
                if (!estAdmin(req, resp)) return;
                Optional<Produit> p = service.trouver(lireId(req));
                if (p.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
                    return;
                }
                req.setAttribute("produit", p.get());
                formulaire(req, resp);
            }
            default -> liste(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!estAdmin(req, resp)) return;

        String action = req.getParameter("action");
        if ("supprimer".equals(action)) {
            long id = lireId(req);
            Optional<Produit> p = service.trouver(id);
            if (p.isPresent() && service.supprimer(id)) {
                Vues.flash(req, "Produit « " + p.get().getNom() + " » supprimé.");
            }
            // Post/Redirect/Get : on redirige après un POST réussi
            Vues.rediriger(req, resp, "/produits");
            return;
        }

        // action = enregistrer (création si id = 0, sinon modification)
        Map<String, String> erreurs = new HashMap<>();
        Produit saisi = service.valider(
                req.getParameter("nom"),
                req.getParameter("description"),
                req.getParameter("categorie"),
                req.getParameter("prix"),
                req.getParameter("stock"),
                erreurs);
        saisi.setId(lireId(req));

        if (!erreurs.isEmpty()) {
            // Erreurs → FORWARD vers le formulaire : on garde la saisie et les messages
            // dans la requête (aucune nouvelle requête n'est faite).
            req.setAttribute("produit", saisi);
            req.setAttribute("erreurs", erreurs);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            formulaire(req, resp);
            return;
        }

        boolean creation = saisi.getId() == 0;
        Produit p = service.enregistrer(saisi);
        Vues.flash(req, "Produit « " + p.getNom() + " » " + (creation ? "créé." : "modifié."));
        // Succès → REDIRECT (pattern Post/Redirect/Get) : un F5 ne renverra pas le formulaire.
        Vues.rediriger(req, resp, "/produits?action=detail&id=" + p.getId());
    }

    /** Appelée UNE SEULE FOIS, à l'arrêt de l'application (§ 2.3.5). */
    @Override
    public void destroy() {
        log("destroy() — libération des ressources du catalogue");
        service = null;
    }

    // ------------------------------------------------------------------ actions

    private void liste(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String q = req.getParameter("q");

        // Compteur global en portée application (thread-safe)
        AtomicLong compteur = (AtomicLong) getServletContext().getAttribute("compteurVisites");
        compteur.incrementAndGet();

        // Données pour la vue : portée REQUÊTE
        req.setAttribute("produits", service.lister(q));
        req.setAttribute("q", q);
        req.setAttribute("stockParCategorie", service.stockParCategorie());
        Vues.afficher(req, resp, "produits/liste");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Optional<Produit> p = service.trouver(lireId(req));
        if (p.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
            return;
        }
        req.setAttribute("produit", p.get());
        Vues.afficher(req, resp, "produits/detail");
    }

    private void formulaire(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("categories", ProduitService.categories());
        Vues.afficher(req, resp, "produits/formulaire");
    }

    // -------------------------------------------------------------- utilitaires

    /** Lecture défensive d'un paramètre : il vient du client, il peut être absent ou faux. */
    private long lireId(HttpServletRequest req) {
        try {
            return Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Vérifie que l'utilisateur en session est administrateur.
     * (La sécurité déclarative sera vue en Partie 7 ; ici, contrôle « à la main ».)
     */
    private boolean estAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Utilisateur u = Vues.utilisateur(req);
        if (u == null) {
            Vues.flash(req, "Connectez-vous pour gérer le catalogue.");
            Vues.rediriger(req, resp, "/connexion");
            return false;
        }
        if (!u.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Réservé aux administrateurs");
            return false;
        }
        return true;
    }
}

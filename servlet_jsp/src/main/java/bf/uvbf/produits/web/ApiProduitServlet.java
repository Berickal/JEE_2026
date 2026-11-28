package bf.uvbf.produits.web;

import bf.uvbf.produits.model.Produit;
import bf.uvbf.produits.model.ProduitService;
import bf.uvbf.produits.model.Utilisateur;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implémentation avancée (§ 2.6) : une servlet qui traite TOUTES les méthodes HTTP
 * et renvoie du JSON avec les bons codes de statut (§ 2.2).
 *
 *   GET    /api/produits        200 + liste JSON
 *   GET    /api/produits/3      200 + produit, ou 404
 *   POST   /api/produits        201 Created + en-tête Location       (admin)
 *   PUT    /api/produits/3      200 (modifie stock et/ou prix)       (admin)
 *   DELETE /api/produits/3      204 No Content                       (admin)
 *   HEAD / OPTIONS              gérés automatiquement par HttpServlet
 *
 * Les formulaires HTML ne savent envoyer que GET et POST : on teste avec curl ou Postman
 * (commandes dans le README). En Partie 6, JAX-RS rendra ce code bien plus court.
 */
@WebServlet("/api/produits/*")
public class ApiProduitServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ProduitService service = Vues.service(getServletContext());
        Long id = idDansChemin(req);
        if (id == null) {
            List<Produit> produits = service.lister(req.getParameter("q"));
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < produits.size(); i++) {
                if (i > 0) json.append(",");
                json.append(enJson(produits.get(i)));
            }
            envoyer(resp, HttpServletResponse.SC_OK, json.append("]").toString());
            return;
        }
        Optional<Produit> p = service.trouver(id);
        if (p.isEmpty()) {
            erreur(resp, HttpServletResponse.SC_NOT_FOUND, "Produit " + id + " introuvable");
        } else {
            envoyer(resp, HttpServletResponse.SC_OK, enJson(p.get()));
        }
    }

    /** Création à partir de paramètres de formulaire (application/x-www-form-urlencoded). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!autorise(req, resp)) return;
        ProduitService service = Vues.service(getServletContext());
        Map<String, String> erreurs = new HashMap<>();
        Produit p = service.valider(req.getParameter("nom"), req.getParameter("description"),
                req.getParameter("categorie"), req.getParameter("prix"), req.getParameter("stock"), erreurs);
        if (!erreurs.isEmpty()) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, erreurs.toString());
            return;
        }
        service.enregistrer(p);
        resp.setHeader("Location", req.getContextPath() + "/api/produits/" + p.getId());
        envoyer(resp, HttpServletResponse.SC_CREATED, enJson(p));
    }

    /**
     * Modification partielle : PUT /api/produits/3?stock=10&prix=7000
     * (getParameter() ne lit pas le corps d'un PUT : on passe les valeurs dans l'URL).
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!autorise(req, resp)) return;
        Optional<Produit> trouve = produitCible(req, resp);
        if (trouve.isEmpty()) return;
        Produit p = trouve.get();
        try {
            if (req.getParameter("stock") != null) {
                int stock = Integer.parseInt(req.getParameter("stock"));
                if (stock < 0) throw new NumberFormatException();
                p.setStock(stock);
            }
            if (req.getParameter("prix") != null) {
                long prix = Long.parseLong(req.getParameter("prix"));
                if (prix < 0) throw new NumberFormatException();
                p.setPrix(prix);
            }
        } catch (NumberFormatException e) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "stock et prix : entiers positifs attendus");
            return;
        }
        envoyer(resp, HttpServletResponse.SC_OK, enJson(p));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!autorise(req, resp)) return;
        Optional<Produit> p = produitCible(req, resp);
        if (p.isEmpty()) return;
        Vues.service(getServletContext()).supprimer(p.get().getId());
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);      // 204 : succès, pas de corps
    }

    // ---------------------------------------------------------------- utilitaires

    /** /api/produits/3 → getPathInfo() = "/3" */
    private Long idDansChemin(HttpServletRequest req) {
        String info = req.getPathInfo();
        if (info == null || info.equals("/")) return null;
        try {
            return Long.parseLong(info.substring(1));
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    private Optional<Produit> produitCible(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = idDansChemin(req);
        Optional<Produit> p = id == null ? Optional.empty() : Vues.service(getServletContext()).trouver(id);
        if (p.isEmpty()) erreur(resp, HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
        return p;
    }

    private boolean autorise(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Utilisateur u = Vues.utilisateur(req);
        if (u == null) {
            erreur(resp, HttpServletResponse.SC_UNAUTHORIZED, "Connexion requise");      // 401
            return false;
        }
        if (!u.isAdmin()) {
            erreur(resp, HttpServletResponse.SC_FORBIDDEN, "Réservé aux administrateurs"); // 403
            return false;
        }
        return true;
    }

    private void envoyer(HttpServletResponse resp, int statut, String json) throws IOException {
        resp.setStatus(statut);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().print(json);
    }

    private void erreur(HttpServletResponse resp, int statut, String message) throws IOException {
        envoyer(resp, statut, "{\"erreur\":\"" + echapper(message) + "\"}");
    }

    /** Sérialisation JSON « à la main » (JSON-B le fera automatiquement en Partie 6). */
    private String enJson(Produit p) {
        return "{\"id\":" + p.getId()
                + ",\"nom\":\"" + echapper(p.getNom()) + "\""
                + ",\"description\":\"" + echapper(p.getDescription()) + "\""
                + ",\"categorie\":\"" + echapper(p.getCategorie()) + "\""
                + ",\"prix\":" + p.getPrix()
                + ",\"stock\":" + p.getStock() + "}";
    }

    private static String echapper(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> {
                    if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
                    else b.append(c);
                }
            }
        }
        return b.toString();
    }
}

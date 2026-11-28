package bf.uvbf.produits.web;

import bf.uvbf.produits.model.LignePanier;
import bf.uvbf.produits.model.Produit;
import bf.uvbf.produits.model.ProduitService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Panier : exemple typique de donnée en portée SESSION (§ 5 et 6).
 *
 * Contrairement à un cookie (texte, 4 Ko max, côté client), la session peut
 * contenir n'importe quel objet Java : ici une Map<idProduit, quantité>.
 * Chaque navigateur a son propre panier.
 *
 * Actions (POST) : ajouter, retirer, vider, et terminer qui détruit la session
 * avec invalidate().
 */
@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    public static final String PANIER = "panier";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ProduitService service = Vues.service(getServletContext());
        List<LignePanier> lignes = new ArrayList<>();
        long total = 0;
        for (Map.Entry<Long, Integer> e : panier(req.getSession()).entrySet()) {
            Optional<Produit> p = service.trouver(e.getKey());
            if (p.isPresent()) {
                LignePanier l = new LignePanier(p.get(), e.getValue());
                lignes.add(l);
                total += l.getSousTotal();
            }
        }
        req.setAttribute("lignes", lignes);
        req.setAttribute("total", total);

        // Informations sur la session, affichées sous le panier
        HttpSession session = req.getSession();
        req.setAttribute("sessionCreation", new Date(session.getCreationTime()));
        req.setAttribute("sessionDernierAcces", new Date(session.getLastAccessedTime()));
        Vues.afficher(req, resp, "panier");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("terminer".equals(req.getParameter("action"))) {
            terminerSession(req, resp);
            return;
        }
        HttpSession session = req.getSession();          // crée la session si nécessaire
        Map<Long, Integer> panier = panier(session);
        String action = req.getParameter("action");
        long id;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            id = 0;
        }

        switch (action == null ? "" : action) {
            case "ajouter" -> {
                Optional<Produit> p = Vues.service(getServletContext()).trouver(id);
                if (p.isEmpty() || !p.get().isEnStock()) {
                    Vues.flash(req, "Ce produit n'est pas disponible.");
                } else if (panier.getOrDefault(id, 0) >= p.get().getStock()) {
                    Vues.flash(req, "Stock insuffisant pour « " + p.get().getNom() + " ».");
                } else {
                    panier.merge(id, 1, Integer::sum);
                    Vues.flash(req, "« " + p.get().getNom() + " » ajouté au panier.");
                }
            }
            case "retirer" -> panier.computeIfPresent(id, (k, q) -> q > 1 ? q - 1 : null);
            case "vider" -> panier.clear();
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
        }
        if (resp.isCommitted()) return;

        // Pour « ajouter », on revient sur la page d'origine si elle est indiquée
        String retour = req.getParameter("retour");
        Vues.rediriger(req, resp, retour != null && retour.startsWith("/") ? retour : "/panier");
    }

    /**
     * Termine la session : invalidate() détruit la session et TOUS ses attributs
     * (panier, message flash...). C'est ce que fait une déconnexion.
     * getSession(false) renvoie la session existante sans en créer une si elle n'existe pas.
     */
    private void terminerSession(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String ancienId = session == null ? null : session.getId();
        if (session != null) {
            session.invalidate();
        }
        // flash() appelle getSession() : une NOUVELLE session est créée, avec un nouvel identifiant
        Vues.flash(req, "Session terminée" + (ancienId == null ? "" : " (ancien identifiant : " + ancienId + ")")
                + ". Le panier est vide et une nouvelle session a été créée.");
        Vues.rediriger(req, resp, "/panier");
    }

    /** Récupère (ou crée) le panier stocké dans la session. */
    @SuppressWarnings("unchecked")
    static Map<Long, Integer> panier(HttpSession session) {
        Map<Long, Integer> panier = (Map<Long, Integer>) session.getAttribute(PANIER);
        if (panier == null) {
            panier = new LinkedHashMap<>();
            session.setAttribute(PANIER, panier);
        }
        return panier;
    }
}

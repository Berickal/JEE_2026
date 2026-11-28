package bf.uvbf.produits.web;

import bf.uvbf.produits.model.ProduitService;
import bf.uvbf.produits.model.Utilisateur;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Petites méthodes utilitaires partagées par les contrôleurs.
 */
public final class Vues {

    /** Nom de l'attribut (portée application) qui contient le service métier. */
    public static final String SERVICE = "produitService";
    /** Nom de l'attribut (portée session) qui contient l'utilisateur connecté. */
    public static final String UTILISATEUR = "utilisateur";
    /** Message affiché une seule fois après une redirection (pattern « flash »). */
    public static final String FLASH = "flash";

    private Vues() {
    }

    /**
     * FORWARD côté serveur vers une JSP placée sous /WEB-INF/jsp/ (§ 1.5 et 2.4).
     * Les JSP sous /WEB-INF/ ne sont jamais accessibles directement par le navigateur :
     * on passe obligatoirement par le contrôleur.
     */
    public static void afficher(HttpServletRequest req, HttpServletResponse resp, String vue)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + vue + ".jsp").forward(req, resp);
    }

    /** REDIRECT côté client : le navigateur fait une nouvelle requête GET. */
    public static void rediriger(HttpServletRequest req, HttpServletResponse resp, String chemin)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + chemin);
    }

    /** Message « flash » : survit à une redirection car il est stocké en session. */
    public static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute(FLASH, message);
    }

    public static ProduitService service(ServletContext ctx) {
        return (ProduitService) ctx.getAttribute(SERVICE);
    }

    /** getSession(false) : renvoie la session existante SANS en créer une nouvelle. */
    public static Utilisateur utilisateur(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (Utilisateur) session.getAttribute(UTILISATEUR);
    }
}

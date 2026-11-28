package bf.uvbf.produits.web;

import bf.uvbf.produits.model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

/**
 * Connexion : illustre les SESSIONS (§ 5) et les COOKIES (§ 4).
 *
 * - L'utilisateur connecté est stocké côté SERVEUR, dans la HttpSession.
 *   Seul l'identifiant JSESSIONID circule (dans un cookie géré par le conteneur).
 * - Le cookie « dernierLogin » (option « Se souvenir de moi ») stocke côté CLIENT
 *   uniquement le login, pour pré-remplir le formulaire. Jamais le mot de passe !
 */
@WebServlet("/connexion")
public class ConnexionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String COOKIE_LOGIN = "dernierLogin";

    /** Comptes de démonstration (en vrai : base de données + mots de passe hachés, Partie 7). */
    private static final Map<String, String[]> COMPTES = Map.of(
            "admin", new String[]{"admin123", "Administrateur du catalogue", "ADMIN"},
            "awa", new String[]{"client123", "Awa Ouédraogo", "CLIENT"});

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Lecture d'un cookie : on parcourt le tableau (il peut être null !)
        String dernierLogin = "";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (COOKIE_LOGIN.equals(c.getName())) {
                    dernierLogin = c.getValue();
                }
            }
        }
        req.setAttribute("login", dernierLogin);
        Vues.afficher(req, resp, "connexion");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String login = req.getParameter("login") == null ? "" : req.getParameter("login").trim();
        String motDePasse = req.getParameter("motDePasse");
        String[] compte = COMPTES.get(login);

        if (compte == null || !compte[0].equals(motDePasse)) {
            req.setAttribute("login", login);
            req.setAttribute("erreur", "Identifiant ou mot de passe incorrect.");
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            Vues.afficher(req, resp, "connexion");
            return;
        }

        // --- SESSION ---------------------------------------------------------
        HttpSession session = req.getSession();      // crée la session si absente
        req.changeSessionId();                       // nouvel ID après connexion (anti « fixation »)
        session.setAttribute(Vues.UTILISATEUR, new Utilisateur(login, compte[1], compte[2]));
        session.setMaxInactiveInterval(20 * 60);     // 20 min d'inactivité (sinon : web.xml)

        // --- COOKIE ----------------------------------------------------------
        Cookie cookie = new Cookie(COOKIE_LOGIN, login);
        cookie.setHttpOnly(true);                    // inaccessible au JavaScript
        cookie.setPath(req.getContextPath());
        if (req.getParameter("seSouvenir") != null) {
            cookie.setMaxAge(60 * 60 * 24 * 30);     // 30 jours
        } else {
            cookie.setMaxAge(0);                     // 0 = demande au navigateur de le supprimer
        }
        resp.addCookie(cookie);

        Vues.flash(req, "Bienvenue " + compte[1] + " !");
        Vues.rediriger(req, resp, "/produits");
    }
}

package bf.uvbf.produits.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/**
 * Préférence d'affichage du catalogue (tableau ou cartes) mémorisée dans un COOKIE (§ 4.1).
 *
 * C'est l'usage « explicite » typique d'un cookie : une donnée non sensible,
 * propre au navigateur, qui doit survivre à la fermeture de celui-ci.
 * La JSP la relit avec l'objet implicite EL : ${cookie.affichage.value}
 */
@WebServlet("/preferences")
public class PreferencesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Set<String> VALEURS = Set.of("tableau", "cartes");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String affichage = req.getParameter("affichage");
        if (!VALEURS.contains(affichage)) {             // toujours valider ce qui vient du client
            affichage = "tableau";
        }
        Cookie cookie = new Cookie("affichage", affichage);
        cookie.setMaxAge(60 * 60 * 24 * 365);           // 1 an
        cookie.setPath(req.getContextPath());           // renvoyé pour toute l'application
        cookie.setHttpOnly(true);
        resp.addCookie(cookie);

        Vues.rediriger(req, resp, "/produits");
    }
}

package bf.uvbf.produits.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Déconnexion : invalidate() détruit la session et toutes ses données
 * (utilisateur, panier...). En POST, car l'action modifie l'état du serveur.
 */
@WebServlet("/deconnexion")
public class DeconnexionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);   // ne pas créer de session pour rien
        if (session != null) {
            session.invalidate();
        }
        Vues.flash(req, "Vous êtes déconnecté.");      // nouvelle session, juste pour le message
        Vues.rediriger(req, resp, "/produits");
    }
}

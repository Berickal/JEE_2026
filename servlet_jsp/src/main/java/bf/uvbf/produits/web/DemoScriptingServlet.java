package bf.uvbf.produits.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Affiche une JSP qui compare les balises de scripting (§ 3.3, à éviter)
 * à leur équivalent moderne EL + JSTL (§ 3.4 et 3.5).
 */
@WebServlet("/demo/scripting")
public class DemoScriptingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("produits", Vues.service(getServletContext()).lister(null));
        Vues.afficher(req, resp, "demo/scripting");
    }
}

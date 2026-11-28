package bf.uvbf.produits.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Les quatre PORTÉES des attributs (§ 6).
 *
 * Le même nom d'attribut « exemple » est placé dans plusieurs portées :
 * la JSP montre que ${exemple} cherche dans l'ordre page → request → session → application.
 * Les compteurs montrent la durée de vie de chaque portée :
 *  - requête : toujours 1 (nouvelle requête = nouvel objet) ;
 *  - session : augmente pour CE navigateur seulement ;
 *  - application : augmente pour TOUS les visiteurs.
 */
@WebServlet("/portees")
public class PorteesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Portée application (ServletContext)
        getServletContext().setAttribute("exemple", "valeur APPLICATION");
        AtomicInteger app = (AtomicInteger) getServletContext().getAttribute("compteurPortees");
        if (app == null) {
            // initialisation paresseuse : synchronisée car plusieurs threads peuvent arriver ici
            synchronized (this) {
                app = (AtomicInteger) getServletContext().getAttribute("compteurPortees");
                if (app == null) {
                    app = new AtomicInteger();
                    getServletContext().setAttribute("compteurPortees", app);
                }
            }
        }
        app.incrementAndGet();

        // Portée session
        HttpSession session = req.getSession();
        session.setAttribute("exemple", "valeur SESSION");
        Integer s = (Integer) session.getAttribute("compteurSession");
        session.setAttribute("compteurSession", s == null ? 1 : s + 1);

        // Portée requête
        req.setAttribute("exemple", "valeur REQUÊTE");
        req.setAttribute("compteurRequete", 1);

        // (la portée page est définie dans la JSP elle-même avec <c:set scope="page">)
        Vues.afficher(req, resp, "portees");
    }
}

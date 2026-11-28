package bf.uvbf.produits.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * La servlet la plus simple possible (§ 2.4 « Création d'une servlet ») :
 * elle écrit elle-même le HTML avec un PrintWriter, sans JSP.
 *
 * Essayez : /hello  puis  /hello?nom=Awa
 *
 * Cela montre aussi pourquoi on utilise des JSP pour les vues : écrire du HTML
 * dans des chaînes Java devient vite illisible.
 */
@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nom = request.getParameter("nom");
        if (nom == null || nom.isBlank()) {
            nom = "World";
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"fr\"><head><meta charset=\"UTF-8\"><title>Hello</title></head><body>");
        out.println("<h1>Hello, " + echapper(nom) + "!</h1>");
        out.println("<p>Réponse générée par <code>" + getClass().getSimpleName() + "</code>"
                + " pour une requête " + request.getMethod() + ".</p>");
        out.println("<p><a href=\"" + request.getContextPath() + "/produits\">Retour au catalogue</a></p>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);   // même réponse pour GET et POST
    }

    /** Échappement HTML minimal : ne JAMAIS renvoyer tel quel un paramètre (faille XSS). */
    private static String echapper(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}

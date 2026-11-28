package bf.uvbf.produits.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Affiche ce que la servlet peut lire dans HttpServletRequest (§ 2.2 et 2.4) :
 * ligne de commande, en-têtes, paramètres, informations réseau.
 *
 * Essayez :  /infos-requete?nom=Kaboré&age=21  puis le formulaire POST de la page.
 */
@WebServlet("/infos-requete")
public class InfosRequeteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 1. Ligne de commande et informations générales
        Map<String, Object> general = new LinkedHashMap<>();
        general.put("getMethod()", req.getMethod());
        general.put("getRequestURI()", req.getRequestURI());
        general.put("getQueryString()", req.getQueryString());
        general.put("getProtocol()", req.getProtocol());
        general.put("getScheme()", req.getScheme());
        general.put("getServerName()", req.getServerName());
        general.put("getServerPort()", req.getServerPort());
        general.put("getContextPath()", req.getContextPath());
        general.put("getServletPath()", req.getServletPath());
        general.put("getRemoteAddr()", req.getRemoteAddr());
        general.put("getContentType()", req.getContentType());
        general.put("getContentLength()", req.getContentLength());
        general.put("getLocale()", req.getLocale());

        // 2. En-têtes HTTP
        Map<String, String> entetes = new LinkedHashMap<>();
        for (String nom : Collections.list(req.getHeaderNames())) {
            entetes.put(nom, req.getHeader(nom));
        }

        // 3. Paramètres (URL en GET, corps du formulaire en POST)
        Map<String, String[]> parametres = req.getParameterMap();

        req.setAttribute("general", general);
        req.setAttribute("entetes", entetes);
        req.setAttribute("parametres", parametres);
        Vues.afficher(req, resp, "infos-requete");
    }

    /** Un formulaire POST arrive ici : on affiche la même page (paramètres lus dans le corps). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}

package bf.uvbf.produits.web;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rend visible le CYCLE DE VIE d'une servlet (§ 2.3).
 *
 * Pas de loadOnStartup : la classe est chargée et instanciée à la PREMIÈRE requête.
 * Rechargez la page plusieurs fois et observez :
 *  - le constructeur et init() ne sont appelés qu'une fois (même heure, même instance) ;
 *  - service() est appelé à chaque requête, chacune dans un thread du serveur.
 * Ouvrez la page dans deux navigateurs : même instance, compteur partagé.
 */
@WebServlet("/cycle-de-vie")
public class CycleDeVieServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final String heureConstruction;
    private String heureInit;
    // Attribut partagé entre tous les threads → il doit être thread-safe
    private final AtomicInteger appels = new AtomicInteger();
    private final List<String> historique = Collections.synchronizedList(new ArrayList<>());

    /** Étape 2 : instanciation (une seule fois). */
    public CycleDeVieServlet() {
        heureConstruction = LocalTime.now().format(HEURE);
        System.out.println("[CycleDeVieServlet] constructeur appelé");
    }

    /** Étape 3 : initialisation (une seule fois). */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);    // indispensable quand on redéfinit init(ServletConfig)
        heureInit = LocalTime.now().format(HEURE);
        log("init() appelé");
    }

    /** Étape 4 : à CHAQUE requête, service() est appelé puis délègue à doGet(), doPost()... */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int n = appels.incrementAndGet();
        historique.add(0, "Appel n°" + n + " à " + LocalTime.now().format(HEURE)
                + " — " + req.getMethod() + " — thread « " + Thread.currentThread().getName() + " »");
        if (historique.size() > 10) historique.remove(10);
        super.service(req, resp);      // HttpServlet.service() choisit doGet / doPost selon la méthode
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("instance", Integer.toHexString(System.identityHashCode(this)));
        req.setAttribute("heureConstruction", heureConstruction);
        req.setAttribute("heureInit", heureInit);
        req.setAttribute("appels", appels.get());
        synchronized (historique) {
            req.setAttribute("historique", new ArrayList<>(historique));
        }
        Vues.afficher(req, resp, "cycle-de-vie");
    }

    /** Étape 5 : destruction (une seule fois, à l'arrêt ou au redéploiement). */
    @Override
    public void destroy() {
        log("destroy() appelé après " + appels.get() + " requêtes");
    }
}

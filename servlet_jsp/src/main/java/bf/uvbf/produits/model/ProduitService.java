package bf.uvbf.produits.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * MODÈLE (MVC) — logique métier et stockage des produits.
 *
 * Le stockage est en mémoire (les données sont perdues à l'arrêt du serveur) :
 * la persistance en base de données sera vue en Partie 5 (JPA).
 *
 * Une seule instance est partagée par toutes les requêtes (portée application),
 * et chaque requête s'exécute dans son propre thread : les structures utilisées
 * doivent donc être thread-safe (ConcurrentHashMap, AtomicLong).
 *
 * Remarque MVC : les règles métier (validation, calculs) sont ICI,
 * pas dans la servlet. Le contrôleur se contente d'orchestrer.
 */
public class ProduitService {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Produit> lister(String recherche) {
        List<Produit> resultat = new ArrayList<>();
        for (Produit p : produits.values()) {
            if (recherche == null || recherche.isBlank()
                    || p.getNom().toLowerCase().contains(recherche.toLowerCase().trim())) {
                resultat.add(p);
            }
        }
        resultat.sort(Comparator.comparing(Produit::getId));
        return resultat;
    }

    public Optional<Produit> trouver(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    public Produit enregistrer(Produit p) {
        if (p.getId() == 0) {
            p.setId(sequence.incrementAndGet());
        }
        produits.put(p.getId(), p);
        return p;
    }

    public boolean supprimer(long id) {
        return produits.remove(id) != null;
    }

    public int nombre() {
        return produits.size();
    }

    /**
     * Construit un produit à partir des valeurs saisies dans le formulaire
     * et remplit la map des erreurs (clé = nom du champ).
     */
    public Produit valider(String nom, String description, String categorie,
                           String prix, String stock, Map<String, String> erreurs) {
        Produit p = new Produit();
        p.setNom(nom == null ? "" : nom.trim());
        p.setDescription(description == null ? "" : description.trim());
        p.setCategorie(categorie == null ? "" : categorie.trim());

        if (p.getNom().isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (p.getNom().length() > 80) {
            erreurs.put("nom", "80 caractères maximum.");
        }
        try {
            p.setPrix(Long.parseLong(prix.trim()));
            if (p.getPrix() < 0) erreurs.put("prix", "Le prix doit être positif.");
        } catch (NumberFormatException | NullPointerException e) {
            erreurs.put("prix", "Le prix doit être un nombre entier (FCFA).");
        }
        try {
            p.setStock(Integer.parseInt(stock.trim()));
            if (p.getStock() < 0) erreurs.put("stock", "Le stock ne peut pas être négatif.");
        } catch (NumberFormatException | NullPointerException e) {
            erreurs.put("stock", "Le stock doit être un nombre entier.");
        }
        return p;
    }

    /** Catégories proposées dans le formulaire. */
    public static List<String> categories() {
        return List.of("Informatique", "Téléphonie", "Accessoires", "Bureautique");
    }

    /** Jeu de données de démonstration (chargé au démarrage). */
    public void chargerDonneesDemo() {
        enregistrer(new Produit("Souris sans fil", "Souris optique 2,4 GHz, 1600 dpi", "Accessoires", 7500, 25));
        enregistrer(new Produit("Clavier AZERTY", "Clavier USB filaire, touches silencieuses", "Accessoires", 12000, 12));
        enregistrer(new Produit("Ordinateur portable 15\"", "Core i5, 16 Go RAM, SSD 512 Go", "Informatique", 385000, 4));
        enregistrer(new Produit("Smartphone Android", "Écran 6,5\", 128 Go, double SIM", "Téléphonie", 145000, 0));
        enregistrer(new Produit("Clé USB 64 Go", "USB 3.2", "Accessoires", 6000, 40));
        enregistrer(new Produit("Imprimante laser", "Monochrome, recto-verso, Wi-Fi", "Bureautique", 98000, 3));
    }

    /** Résumé par catégorie : utilisé pour illustrer c:forEach sur une Map. */
    public Map<String, Integer> stockParCategorie() {
        Map<String, Integer> res = new LinkedHashMap<>();
        for (String c : categories()) res.put(c, 0);
        for (Produit p : produits.values()) res.merge(p.getCategorie(), p.getStock(), Integer::sum);
        return res;
    }
}

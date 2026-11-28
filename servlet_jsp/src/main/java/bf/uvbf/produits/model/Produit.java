package bf.uvbf.produits.model;

import java.io.Serializable;

/**
 * MODÈLE (MVC) — un produit du catalogue.
 *
 * C'est un JavaBean : constructeur sans argument + getters/setters.
 * Ainsi, dans une JSP, l'EL ${p.nom} appelle automatiquement getNom()
 * (voir § 3.4 « Expression Language »).
 */
public class Produit implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String nom;
    private String description;
    private String categorie;
    private long prix;      // en FCFA (pas de centimes)
    private int stock;

    public Produit() {
    }

    public Produit(String nom, String description, String categorie, long prix, int stock) {
        this.nom = nom;
        this.description = description;
        this.categorie = categorie;
        this.prix = prix;
        this.stock = stock;
    }

    /** Propriété calculée : utilisable en EL avec ${p.enStock}. */
    public boolean isEnStock() {
        return stock > 0;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public long getPrix() { return prix; }
    public void setPrix(long prix) { this.prix = prix; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}

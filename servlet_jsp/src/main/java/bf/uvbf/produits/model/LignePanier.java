package bf.uvbf.produits.model;

/**
 * Une ligne du panier affichée par la vue (JavaBean en lecture seule).
 */
public class LignePanier {

    private final Produit produit;
    private final int quantite;

    public LignePanier(Produit produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }

    public Produit getProduit() { return produit; }
    public int getQuantite() { return quantite; }
    public long getSousTotal() { return produit.getPrix() * quantite; }
}

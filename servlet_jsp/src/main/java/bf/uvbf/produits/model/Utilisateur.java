package bf.uvbf.produits.model;

import java.io.Serializable;

/**
 * Utilisateur connecté, stocké en SESSION (§ 5).
 * Serializable : le serveur peut sauvegarder/répliquer les sessions.
 */
public class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String login;
    private final String nomComplet;
    private final String role;

    public Utilisateur(String login, String nomComplet, String role) {
        this.login = login;
        this.nomComplet = nomComplet;
        this.role = role;
    }

    public String getLogin() { return login; }
    public String getNomComplet() { return nomComplet; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
}

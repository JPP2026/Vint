package fr.vint.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires des calculs du panier
 */
class PanierTest {

    private Utilisateur acheteur;
    private Utilisateur vendeur1;
    private Utilisateur vendeur2;
    private Panier panier;

    /**
     * Avant chaque test on repart d'un panier vide et de 2 vendeurs
     */
    @BeforeEach
    void preparer() {
        acheteur = utilisateur(1L, "acheteur");
        vendeur1 = utilisateur(2L, "vendeur1");
        vendeur2 = utilisateur(3L, "vendeur2");
        panier = new Panier(acheteur);
    }

    /** Un panier vide coûte 0 et n'a pas de frais de port */
    @Test
    void panierVide() {
        assertTrue(panier.estVide());
        assertEquals(0, panier.getTotal().compareTo(BigDecimal.ZERO));
    }

    /** On ne peut pas ajouter deux fois le même article */
    @Test
    void pasDeDoublon() {
        Annonce a = annonce(10L, "25", vendeur1);
        assertTrue(panier.ajouter(a));
        assertFalse(panier.ajouter(a));
        assertEquals(1, panier.getAnnonces().size());
    }

    /** 2 articles du même vendeur = 1 seul colis = 3,99 € de port */
    @Test
    void unSeulColisPourUnVendeur() {
        panier.ajouter(annonce(10L, "25", vendeur1));
        panier.ajouter(annonce(11L, "15", vendeur1));
        assertEquals(new BigDecimal("40"), panier.getSousTotal());
        assertEquals(new BigDecimal("3.99"), panier.getFraisLivraison());
        assertEquals(new BigDecimal("43.99"), panier.getTotal());
    }

    /** 2 vendeurs différents = 2 colis = 7,98 € de port */
    @Test
    void deuxColisPourDeuxVendeurs() {
        panier.ajouter(annonce(10L, "25", vendeur1));
        panier.ajouter(annonce(11L, "15", vendeur2));
        assertEquals(2, panier.getNombreVendeurs());
        assertEquals(new BigDecimal("7.98"), panier.getFraisLivraison());
    }

    /** vider() enlève tout des deux côtés */
    @Test
    void viderLePanier() {
        Annonce a = annonce(10L, "25", vendeur1);
        panier.ajouter(a);
        panier.vider();
        assertTrue(panier.estVide());
        assertTrue(a.getPaniers().isEmpty());
    }

    /** Une commande avance étape par étape et s'arrête à "livrée" */
    @Test
    void suiviDeCommande() {
        Commande c = new Commande(acheteur, vendeur1);
        assertEquals(StatutCommande.PASSEE, c.getStatut());
        assertTrue(c.avancer());
        assertTrue(c.avancer());
        assertTrue(c.avancer());
        assertEquals(StatutCommande.LIVREE, c.getStatut());
        assertFalse(c.avancer()); // on ne peut pas aller plus loin
        assertTrue(c.peutEtreNotee());
    }

    // ---- petites méthodes pour créer des objets de test ----

    private Utilisateur utilisateur(Long id, String nom) {
        Utilisateur u = new Utilisateur(nom, nom + "@test.fr", "hash");
        u.setId(id);
        u.setProfil(new Profil());
        return u;
    }

    private Annonce annonce(Long id, String prix, Utilisateur vendeur) {
        Annonce a = new Annonce("Article " + id, null, new BigDecimal(prix), new Vetement(), vendeur);
        a.setId(id);
        return a;
    }
}

package fr.vint.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Avis laissé par un acheteur après une commande livrée
 */
@Entity
@Table(name = "avis")
public class Avis {

    /** Clé primaire */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Note de 1 à 5 étoiles */
    @Column(nullable = false)
    private int note;

    /** Commentaire facultatif */
    @Column(length = 1000)
    private String commentaire;

    /** Date de publication de l'avis */
    private LocalDateTime dateAvis = LocalDateTime.now();

    /** Acheteur qui a écrit l'avis */
    @ManyToOne(optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    /** Le vendeur noté */
    @ManyToOne(optional = false)
    @JoinColumn(name = "vendeur_id")
    private Utilisateur vendeur;

    /** La commande concernée */
    @OneToOne(optional = false)
    @JoinColumn(name = "commande_id", unique = true)
    private Commande commande;

    /** Constructeur vide pour JPA */
    public Avis() {
    }

    /**
     * Crée un avis à partir d'une commande
     *
     * @param commande    la commande livrée
     * @param note        note de 1 à 5
     * @param commentaire commentaire (peut être vide)
     */
    public Avis(Commande commande, int note, String commentaire) {
        this.commande = commande;
        this.auteur = commande.getAcheteur();
        this.vendeur = commande.getVendeur();
        this.note = note;
        this.commentaire = commentaire;
    }

    /** @return l'identifiant */
    public Long getId() {
        return id;
    }

    /** @param id l'identifiant */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return la note */
    public int getNote() {
        return note;
    }

    /** @param note la note */
    public void setNote(int note) {
        this.note = note;
    }

    /** @return le commentaire */
    public String getCommentaire() {
        return commentaire;
    }

    /** @param commentaire le commentaire */
    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    /** @return la date */
    public LocalDateTime getDateAvis() {
        return dateAvis;
    }

    /** @param dateAvis la date */
    public void setDateAvis(LocalDateTime dateAvis) {
        this.dateAvis = dateAvis;
    }

    /** @return l'auteur */
    public Utilisateur getAuteur() {
        return auteur;
    }

    /** @param auteur l'auteur */
    public void setAuteur(Utilisateur auteur) {
        this.auteur = auteur;
    }

    /** @return le vendeur noté */
    public Utilisateur getVendeur() {
        return vendeur;
    }

    /** @param vendeur le vendeur noté */
    public void setVendeur(Utilisateur vendeur) {
        this.vendeur = vendeur;
    }

    /** @return la commande */
    public Commande getCommande() {
        return commande;
    }

    /** @param commande la commande */
    public void setCommande(Commande commande) {
        this.commande = commande;
    }
}

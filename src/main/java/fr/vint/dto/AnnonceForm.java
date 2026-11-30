package fr.vint.dto;

import fr.vint.model.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Classe qui représente le formulaire Ajouter ou modifier un article
 */
public class AnnonceForm {

    /** Titre de l'annonce */
    @NotBlank(message = "Donne un titre à ton article") //champ obligatoire
    @Size(max = 80, message = "80 caractères max")
    private String titre;

    /** Description du vêtement */
    @Size(max = 2000, message = "2000 caractères max")
    private String description;

    /** Prix en euros */
    @NotNull(message = "Indique un prix")
    @DecimalMin(value = "1.00", message = "Le prix minimum est 1 €")
    @DecimalMax(value = "5000.00", message = "Le prix maximum est 5000 €") //prix entre 1 et 5000 €
    private BigDecimal prix;

    /** Catégorie du vêtement */
    @NotNull(message = "Choisis une catégorie")
    private TypeVetement type;

    /** Taille du vêtement */
    @NotNull(message = "Choisis une taille")
    private TailleVetement taille;

    /** Couleur du vêtement */
    @NotNull(message = "Choisis une couleur")
    private CouleurVetement couleur;

    /** État du vêtement */
    @NotNull(message = "Choisis l'état")
    private EtatVetement etat;

    /** Rayon dans lequel se trouve l'article */
    @NotNull(message = "Choisis un rayon")
    private Genre genre;

    /** Marque */
    @Size(max = 40) //40 caractères max
    private String marque;

    /**
     * Constructeur vide pour que Spring puisse remplir l'objet avec le formulaire
     */
    public AnnonceForm() {
    }

    /**
     * Fct qui permet de pré-remplir le formulaire avec une annonce existante (pour la modification)
     *
     * @param a l'annonce à modifier
     * @return le formulaire rempli
     */
    public static AnnonceForm depuis(Annonce a) {
        AnnonceForm f = new AnnonceForm();
        f.titre = a.getTitre();
        f.description = a.getDescription();
        f.prix = a.getPrix();
        f.type = a.getVetement().getType();
        f.taille = a.getVetement().getTaille();
        f.couleur = a.getVetement().getCouleur();
        f.etat = a.getVetement().getEtat();
        f.genre = a.getVetement().getGenre();
        f.marque = a.getVetement().getMarque();
        return f;
    }

    /**
     * Fct qui permet de copier les valeurs du formulaire dans l'entité (création ou modification)
     *
     * @param a l'annonce à remplir
     */
    public void copierDans(Annonce a) {
        a.setTitre(titre.trim()); // trim enlève les espaces au début et à la fin
        a.setDescription(description);
        a.setPrix(prix);
        Vetement v;
        if (a.getVetement() == null) {
            v = new Vetement(); // créer le vêtement car n'existe pas encore 
        } else {
            v = a.getVetement(); // modification on garde le même vêtement
        }
        v.setType(type);
        v.setTaille(taille);
        v.setCouleur(couleur);
        v.setEtat(etat);
        v.setGenre(genre);
        // si la marque est vide on met null
        if (marque == null || marque.isBlank()) {
            v.setMarque(null);
        } else {
            v.setMarque(marque.trim());
        }
        a.setVetement(v);
    }

    /** @return titre */
    public String getTitre() {
        return titre;
    }

    /** @param titre titre */
    public void setTitre(String titre) {
        this.titre = titre;
    }

    /** @return description */
    public String getDescription() {
        return description;
    }

    /** @param description description */
    public void setDescription(String description) {
        this.description = description;
    }

    /** @return prix */
    public BigDecimal getPrix() {
        return prix;
    }

    /** @param prix prix */
    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    /** @return type */
    public TypeVetement getType() {
        return type;
    }

    /** @param type type */
    public void setType(TypeVetement type) {
        this.type = type;
    }

    /** @return taille */
    public TailleVetement getTaille() {
        return taille;
    }

    /** @param taille taille */
    public void setTaille(TailleVetement taille) {
        this.taille = taille;
    }

    /** @return couleur */
    public CouleurVetement getCouleur() {
        return couleur;
    }

    /** @param couleur couleur */
    public void setCouleur(CouleurVetement couleur) {
        this.couleur = couleur;
    }

    /** @return état */
    public EtatVetement getEtat() {
        return etat;
    }

    /** @param etat état */
    public void setEtat(EtatVetement etat) {
        this.etat = etat;
    }

    /** @return genre */
    public Genre getGenre() {
        return genre;
    }

    /** @param genre genre */
    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    /** @return marque */
    public String getMarque() {
        return marque;
    }

    /** @param marque marque */
    public void setMarque(String marque) {
        this.marque = marque;
    }
}

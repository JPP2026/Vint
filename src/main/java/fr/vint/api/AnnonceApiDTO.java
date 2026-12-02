package fr.vint.api;

import fr.vint.dto.AnnonceForm;
import fr.vint.model.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Format JSON d'une annonce dans l'API REST
 *
 * @param id              id de l'annonce
 * @param titre           titre
 * @param description     description
 * @param prix            prix en euros
 * @param type            catégorie
 * @param taille          taille
 * @param couleur         couleur
 * @param etat            état
 * @param genre           rayon
 * @param marque          marque
 * @param statut          DISPONIBLE / VENDUE
 * @param vendeurId       id du vendeur (obligatoire pour créer)
 * @param vendeurNom      pseudo du vendeur
 * @param datePublication date de mise en ligne
 */
public record AnnonceApiDTO(
        Long id,
        @NotBlank @Size(max = 80) String titre,
        @Size(max = 2000) String description,
        @NotNull @DecimalMin("1.00") @DecimalMax("5000.00") BigDecimal prix,
        @NotNull TypeVetement type,
        @NotNull TailleVetement taille,
        @NotNull CouleurVetement couleur,
        @NotNull EtatVetement etat,
        @NotNull Genre genre,
        String marque,
        StatutAnnonce statut,
        Long vendeurId,
        String vendeurNom,
        LocalDateTime datePublication
) {

    /**
     * Convertit une entité en DTO pour la renvoyer en JSON
     *
     * @param a l'entité
     * @return le DTO
     */
    public static AnnonceApiDTO depuis(Annonce a) {
        Vetement v = a.getVetement();
        return new AnnonceApiDTO(a.getId(), a.getTitre(), a.getDescription(), a.getPrix(), v.getType(), v.getTaille(), v.getCouleur(), v.getEtat(), v.getGenre(), v.getMarque(), a.getStatut(), a.getVendeur().getId(), a.getVendeur().getNom(), a.getDatePublication());
    }

    /**
     * Convertit le JSON reçu en AnnonceForm pour réutiliser la même logique que le formulaire du site dans AnnonceService
     *
     * @return le formulaire équivalent
     */
    public AnnonceForm versFormulaire() {
        AnnonceForm f = new AnnonceForm();
        f.setTitre(titre);
        f.setDescription(description);
        f.setPrix(prix);
        f.setType(type);
        f.setTaille(taille);
        f.setCouleur(couleur);
        f.setEtat(etat);
        f.setGenre(genre);
        f.setMarque(marque);
        return f;
    }
}

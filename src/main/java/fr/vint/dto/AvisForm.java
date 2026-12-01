package fr.vint.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Formulaire pour laisser un avis sur un vendeur
 */
public class AvisForm {

    /** Note de 1 à 5 */
    @Min(value = 1, message = "Note entre 1 et 5")
    @Max(value = 5, message = "Note entre 1 et 5")
    private int note = 5;

    /** Commentaire facultatif */
    @Size(max = 1000, message = "1000 caractères max")
    private String commentaire;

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
}

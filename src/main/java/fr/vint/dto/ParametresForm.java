package fr.vint.dto;

import fr.vint.model.Utilisateur;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de la page "Paramètres" : infos du compte + profil
 */
public class ParametresForm {

    /** Pseudo */
    @NotBlank(message = "Le pseudo ne peut pas être vide")
    @Size(min = 2, max = 50)
    private String nom;

    /** Adresse de livraison */
    @Size(max = 200)
    private String adresse;

    /** Téléphone */
    @Size(max = 20)
    private String telephone;

    /** Bio du profil */
    @Size(max = 500, message = "500 caractères max")
    private String bio;

    /** Ville du profil */
    @Size(max = 60)
    private String ville;

    /** Mode vacances */
    private boolean modeVacances;

    /** Constructeur vide pour Spring */
    public ParametresForm() {
    }

    /**
     * Pré-remplit le formulaire avec les données actuelles
     *
     * @param u l'utilisateur (avec son profil)
     * @return le formulaire rempli
     */
    public static ParametresForm depuis(Utilisateur u) {
        ParametresForm f = new ParametresForm();
        f.nom = u.getNom();
        f.adresse = u.getAdresse();
        f.telephone = u.getTelephone();
        if (u.getProfil() != null) {
            f.bio = u.getProfil().getBio();
            f.ville = u.getProfil().getVille();
            f.modeVacances = u.getProfil().isModeVacances();
        }
        return f;
    }

    /** @return le pseudo */
    public String getNom() {
        return nom;
    }

    /** @param nom le pseudo */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /** @return l'adresse */
    public String getAdresse() {
        return adresse;
    }

    /** @param adresse l'adresse */
    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    /** @return le téléphone */
    public String getTelephone() {
        return telephone;
    }

    /** @param telephone le téléphone */
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    /** @return la bio */
    public String getBio() {
        return bio;
    }

    /** @param bio la bio */
    public void setBio(String bio) {
        this.bio = bio;
    }

    /** @return la ville */
    public String getVille() {
        return ville;
    }

    /** @param ville la ville */
    public void setVille(String ville) {
        this.ville = ville;
    }

    /** @return true si mode vacances */
    public boolean isModeVacances() {
        return modeVacances;
    }

    /** @param modeVacances le mode vacances */
    public void setModeVacances(boolean modeVacances) {
        this.modeVacances = modeVacances;
    }
}

package fr.vint.service;

import fr.vint.dto.InscriptionDTO;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.exception.RessourceIntrouvableException;
import fr.vint.exception.VintException;
import fr.vint.model.Panier;
import fr.vint.model.Profil;
import fr.vint.model.Utilisateur;
import fr.vint.repository.AnnonceRepository;
import fr.vint.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logique métier autour des utilisateurs : inscription, connexion,modification du profil et gestion des favoris
 */
@Service //indique à Spring de créer un objet de la classe au démarrage et de le garder pour plus tard
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final AnnonceRepository annonceRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructeur UtilisateurService
     *
     * @param utilisateurRepository repository des utilisateurs
     * @param annonceRepository     repository des annonces (favoris)
     * @param passwordEncoder       encodeur BCrypt 
     */
    public UtilisateurService(UtilisateurRepository utilisateurRepository,AnnonceRepository annonceRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.annonceRepository = annonceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //-------- Méthodes pour les inscriptions et les connexions-------------

    /**
     * Crée un nouveau compte
     *
     * @param dto les données du formulaire
     * @return l'utilisateur (publique) créé pour la session
     * @throws VintException si une règle n'est pas respectée (email déjà utilisé, mdp incorrect)
     * 
     */
    @Transactional //enregistre les données si tout réussi sinon rien n'est enregistré
    public UtilisateurPublic inscrire(InscriptionDTO dto) {
        if (!dto.getMotDePasse().equals(dto.getConfirmationMotDePasse())) {
            throw new VintException("Les deux mots de passe ne sont pas identiques");
        }
        // on met l'email en minuscules pour que "Alex@mail.fr" et "alex@mail.fr" soient le même compte
        String email = dto.getEmail().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new VintException("Un compte existe déjà avec cet email");
        }

        String hash = passwordEncoder.encode(dto.getMotDePasse()); //hashe le mdp que l'utilisateur a saisi
        Utilisateur u = new Utilisateur(dto.getNom().trim(), email, hash); //crée utilisateur
        u.setProfil(new Profil());     // relie à un profil vide
        u.setPanier(new Panier(u));    // relie à un nouveau panier vide

        utilisateurRepository.save(u); 
        return UtilisateurPublic.depuis(u);
    }

    //-----------Méthodes pour la lecture et la modification-----------

    /**
     * 
     * Récupère un utilisateur par son id
     *
     * @param id l'id
     * @return l'entité
     * @throws RessourceIntrouvableException s'il n'existe pas
     */
    @Transactional(readOnly = true)
    public Utilisateur getUtilisateur(Long id) {
        Optional<Utilisateur> resultat = utilisateurRepository.findById(id);

        //si personne n'a cet id -> renvoie erreur
        if (resultat.isEmpty()) {
        throw new RessourceIntrouvableException("Utilisateur " + id + " introuvable");
        }

        return resultat.get();
    }
}

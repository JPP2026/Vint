package fr.vint.service;

import fr.vint.dto.ConnexionDTO;
import fr.vint.dto.InscriptionDTO;
import fr.vint.dto.ParametresForm;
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

import java.util.List;

/**
 * Logique métier autour des utilisateurs : inscription, connexion,
 * modification du profil et gestion des favoris.
 * <p>
 * Les controllers ne parlent jamais directement aux repositories, ils passent
 * par les services (c'est là qu'on met les règles métier).
 * </p>
 */
@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final AnnonceRepository annonceRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Injection des dépendances par le constructeur.
     *
     * @param utilisateurRepository repo des utilisateurs
     * @param annonceRepository     repo des annonces (pour les favoris)
     * @param passwordEncoder       encodeur BCrypt (défini dans SecuriteConfig)
     */
    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              AnnonceRepository annonceRepository,
                              PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.annonceRepository = annonceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ===================== Inscription / connexion =====================

    /**
     * Crée un nouveau compte.
     * <ol>
     *     <li>vérifie que les 2 mots de passe sont identiques</li>
     *     <li>vérifie que l'email n'est pas déjà utilisé</li>
     *     <li>hash le mot de passe</li>
     *     <li>crée l'utilisateur avec un profil et un panier vides</li>
     * </ol>
     *
     * @param dto les données du formulaire
     * @return l'utilisateur créé (version publique, pour le mettre en session)
     * @throws VintException si une règle n'est pas respectée
     */
    @Transactional
    public UtilisateurPublic inscrire(InscriptionDTO dto) {
        if (!dto.getMotDePasse().equals(dto.getConfirmationMotDePasse())) {
            throw new VintException("Les deux mots de passe ne sont pas identiques");
        }
        // on met l'email en minuscules pour que "Alex@mail.fr" et "alex@mail.fr" soient le même compte
        String email = dto.getEmail().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new VintException("Un compte existe déjà avec cet email");
        }

        String hash = passwordEncoder.encode(dto.getMotDePasse());
        Utilisateur u = new Utilisateur(dto.getNom().trim(), email, hash);
        u.setProfil(new Profil());     // relation 1-1, sauvegardée grâce au cascade
        u.setPanier(new Panier(u));    // pareil pour le panier

        utilisateurRepository.save(u);
        return UtilisateurPublic.depuis(u);
    }

    /**
     * Vérifie l'email et le mot de passe (c'est le findUser des consignes).
     * <p>
     * On renvoie le même message d'erreur que ce soit l'email ou le mot de passe
     * qui est faux, pour ne pas dire à un pirate quels emails existent.
     * </p>
     *
     * @param dto email + mot de passe saisis
     * @return l'utilisateur public si c'est bon
     * @throws VintException si les identifiants sont faux
     */
    @Transactional(readOnly = true)
    public UtilisateurPublic connecter(ConnexionDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();
        Utilisateur u = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new VintException("Email ou mot de passe incorrect"));

        // matches() hash le mot de passe saisi et le compare au hash en BDD
        if (!passwordEncoder.matches(dto.getMotDePasse(), u.getMotDePasse())) {
            throw new VintException("Email ou mot de passe incorrect");
        }
        return UtilisateurPublic.depuis(u);
    }

    // ===================== Lecture / modification =====================

    /**
     * Récupère un utilisateur par son id.
     *
     * @param id l'id
     * @return l'entité
     * @throws RessourceIntrouvableException s'il n'existe pas
     */
    @Transactional(readOnly = true)
    public Utilisateur getUtilisateur(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur " + id + " introuvable"));
    }

    /**
     * Liste tous les utilisateurs en version publique (utilisé par l'API REST).
     *
     * @return la liste des utilisateurs publics
     */
    @Transactional(readOnly = true)
    public List<UtilisateurPublic> listerPublics() {
        return utilisateurRepository.findAll().stream()
                .map(UtilisateurPublic::depuis)
                .toList();
    }

    /**
     * Met à jour le compte et le profil depuis la page Paramètres.
     * <p>
     * Pas besoin d'appeler save() : dans une méthode @Transactional, Hibernate
     * détecte tout seul que l'objet a changé et fait l'UPDATE à la fin ("dirty checking").
     * </p>
     *
     * @param id   id de l'utilisateur connecté
     * @param form les nouvelles valeurs
     * @return l'utilisateur public mis à jour (le pseudo a pu changer, il faut rafraîchir la session)
     */
    @Transactional
    public UtilisateurPublic modifierParametres(Long id, ParametresForm form) {
        Utilisateur u = getUtilisateur(id);
        u.setNom(form.getNom().trim());
        u.setAdresse(form.getAdresse());
        u.setTelephone(form.getTelephone());

        // au cas où un vieux compte n'aurait pas de profil
        if (u.getProfil() == null) {
            u.setProfil(new Profil());
        }
        u.getProfil().setBio(form.getBio());
        u.getProfil().setVille(form.getVille());
        u.getProfil().setModeVacances(form.isModeVacances());
        return UtilisateurPublic.depuis(u);
    }
}

package fr.vint.service;

import fr.vint.dto.ConnexionDTO;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import fr.vint.dto.ParametresForm;
import fr.vint.model.Annonce;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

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


    /**
     * Vérifie l'email et le mot de passe 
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

    /**
     * Liste tous les utilisateurs en version publique
     *
     * @return la liste des utilisateurs publics
     */
    @Transactional(readOnly = true)
    public List<UtilisateurPublic> listerPublics() {
        //on récupère tous les utilisateurs de la BDD
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();

        // on les convertit un par un en version publique
        List<UtilisateurPublic> resultat = new ArrayList<>();
        for (Utilisateur u : utilisateurs) {
            resultat.add(UtilisateurPublic.depuis(u));
        }

        return resultat;

    }

    /**
     * Met à jour le compte et le profil depuis la page Paramètres
     * 
     * @param id   id de l'utilisateur connecté
     * @param form les nouvelles valeurs
     * @return l'utilisateur public mis à jour
     */
    @Transactional
    public UtilisateurPublic modifierParametres(Long id, ParametresForm form) {
        Utilisateur u = getUtilisateur(id);
        u.setNom(form.getNom().trim());
        u.setAdresse(form.getAdresse());
        u.setTelephone(form.getTelephone());

        // cas où un vieux compte n'aurait pas de profil
        if (u.getProfil() == null) {
            u.setProfil(new Profil());
        }
        u.getProfil().setBio(form.getBio());
        u.getProfil().setVille(form.getVille());
        u.getProfil().setModeVacances(form.isModeVacances());
        return UtilisateurPublic.depuis(u);
    }

    /**
     * Fct qui permet d'ajouter l'annonce aux favoris si elle n'y est pas sinon ça l'enlève
     *
     * @param utilisateurId id de l'utilisateur connecté
     * @param annonceId id de l'annonce
     * @return true si l'annonce est maintenant en favori, false si elle a été retirée
     * @throws VintException si on essaie de mettre sa propre annonce en favori
     */
    @Transactional
    public boolean basculerFavori(Long utilisateurId, Long annonceId) {
        Utilisateur u = getUtilisateur(utilisateurId);
        Annonce a = annonceRepository.findById(annonceId).orElseThrow(() -> new RessourceIntrouvableException("Annonce introuvable"));

        if (a.appartientA(utilisateurId)) {
            throw new VintException("Tu ne peux pas mettre ton propre article en favori");
        }
        if (u.aEnFavori(a)) {
            u.retirerFavori(a);
            return false;
        }
        u.ajouterFavori(a);
        return true;
    }

    /**
     * Liste les favoris d'un utilisateur triés par date de publication
     *
     * @param utilisateurId id de l'utilisateur
     * @return la liste des annonces favorites
     */
    @Transactional(readOnly = true)
    public List<Annonce> getFavoris(Long utilisateurId) {
        return getUtilisateur(utilisateurId).getFavoris().stream().sorted(Comparator.comparing(Annonce::getDatePublication).reversed()).toList();
    }

    /**
     * Récupère juste les ids des favoris
     * Sert dans les vues pour afficher le cœur plein ou vide sur chaque carte
     *
     * @param utilisateurId id de l'utilisateur
     * @return l'ensemble des ids des annonces favorites
     */
    @Transactional(readOnly = true)
    public Set<Long> getIdsFavoris(Long utilisateurId) {
        return getUtilisateur(utilisateurId).getFavoris().stream().map(Annonce::getId).collect(Collectors.toSet());
    }
}

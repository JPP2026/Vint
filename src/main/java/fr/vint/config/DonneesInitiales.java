package fr.vint.config;

import fr.vint.dto.AnnonceForm;
import fr.vint.dto.AvisForm;
import fr.vint.dto.InscriptionDTO;
import fr.vint.dto.ParametresForm;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.model.*;
import fr.vint.repository.UtilisateurRepository;
import fr.vint.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Remplit la base avec des données de démo au premier lancement (si elle est vide)
 * 
 * Comptes créés (mot de passe "vint1234" pour tous) :
 * alex@vint.fr, camille@vint.fr, sami@vint.fr, lea@vint.fr
 */
@Component
public class DonneesInitiales implements CommandLineRunner {

    /** Pour écrire dans la console au démarrage */
    private static final Logger log = LoggerFactory.getLogger(DonneesInitiales.class);

    /** Mot de passe commun aux comptes de démo */
    private static final String MDP_DEMO = "vint1234";

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurService utilisateurService;
    private final AnnonceService annonceService;
    private final PanierService panierService;
    private final CommandeService commandeService;
    private final AvisService avisService;

    /**
     * @param utilisateurRepository repo utilisateurs (juste pour savoir si la base est vide)
     * @param utilisateurService    service utilisateurs
     * @param annonceService        service annonces
     * @param panierService         service panier
     * @param commandeService       service commandes
     * @param avisService           service avis
     */
    public DonneesInitiales(UtilisateurRepository utilisateurRepository, UtilisateurService utilisateurService, AnnonceService annonceService, PanierService panierService, CommandeService commandeService, AvisService avisService) {
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurService = utilisateurService;
        this.annonceService = annonceService;
        this.panierService = panierService;
        this.commandeService = commandeService;
        this.avisService = avisService;
    }

    /**
     * Méthode appelée au démarrage
     *
     * @param args arguments du programme (pas utilisés)
     */
    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            log.info("Base déjà remplie, pas de données de démo ajoutées");
            return;
        }
        log.info("Base vide : création des données de démo...");

        // ---- des utilisateurs avec un profil ----
        UtilisateurPublic alex = creerCompte("Alex.17", "alex@vint.fr", "Lyon",
                "12 rue Mercière, 69002 Lyon", "Je vide mon dressing, envoi rapide !");
        UtilisateurPublic camille = creerCompte("Camille_vtg", "camille@vint.fr", "Nantes",
                "4 quai de la Fosse, 44000 Nantes", "Fan de vintage et de pièces en laine.");
        UtilisateurPublic sami = creerCompte("Sami", "sami@vint.fr", "Lille",
                "30 rue de Béthune, 59000 Lille", "Sneakers et streetwear, prix négociables.");
        UtilisateurPublic lea = creerCompte("Léa.M", "lea@vint.fr", "Bordeaux",
                "8 cours de l'Intendance, 33000 Bordeaux", null);

        // ---- des annonces ----
        annonce(camille, "Pull oversize", "Pull en maille torsadée, très doux. Porté 3 ou 4 fois.",
                "25", TypeVetement.PULL, TailleVetement.M, CouleurVetement.BEIGE, EtatVetement.TRES_BON_ETAT, Genre.FEMME, null);
        annonce(sami, "T-shirt", "T-shirt basique coton épais, coupe droite.",
                "15", TypeVetement.HAUT, TailleVetement.L, CouleurVetement.VERT, EtatVetement.PARFAIT_ETAT, Genre.HOMME, "Nike");
        long jean = annonce(alex, "Jean droit", "Jean brut délavé, taille haute. Longueur 32.",
                "30", TypeVetement.BAS, TailleVetement.S, CouleurVetement.BLEU, EtatVetement.BON_ETAT, Genre.FEMME, "Levi's");
        long baskets = annonce(sami, "Baskets running", "Semelle encore en super état, lavées.",
                "40", TypeVetement.CHAUSSURES, TailleVetement.L, CouleurVetement.NOIR, EtatVetement.TRES_BON_ETAT, Genre.MIXTE, "Nike");
        annonce(alex, "Sweat à capuche", "Sweat gris chiné, poche kangourou.",
                "28", TypeVetement.HAUT, TailleVetement.M, CouleurVetement.GRIS, EtatVetement.BON_ETAT, Genre.MIXTE, null);
        annonce(camille, "Sac tote", "Tote bag en toile épaisse, parfait pour les cours.",
                "12", TypeVetement.ACCESSOIRE, TailleVetement.UNIQUE, CouleurVetement.BEIGE, EtatVetement.NEUF, Genre.MIXTE, null);
        annonce(lea, "Robe midi fleurie", "Robe légère avec ceinture, idéale printemps/été.",
                "22", TypeVetement.ROBE, TailleVetement.S, CouleurVetement.ROSE, EtatVetement.PARFAIT_ETAT, Genre.FEMME, "Sézane");
        annonce(lea, "Manteau en laine", "Manteau long camel, doublure intacte.",
                "65", TypeVetement.MANTEAU, TailleVetement.M, CouleurVetement.MARRON, EtatVetement.TRES_BON_ETAT, Genre.FEMME, null);
        annonce(sami, "Jean baggy", "Coupe très large, ourlet un peu usé (voir description).",
                "32", TypeVetement.BAS, TailleVetement.L, CouleurVetement.BLEU, EtatVetement.ETAT_CORRECT, Genre.HOMME, null);
        annonce(camille, "Cardigan grosse maille", "Boutons en bois, un peu ample.",
                "19", TypeVetement.PULL, TailleVetement.L, CouleurVetement.VERT, EtatVetement.BON_ETAT, Genre.FEMME, null);
        annonce(alex, "Baskets blanches", "Cuir blanc, à peine portées.",
                "35", TypeVetement.CHAUSSURES, TailleVetement.M, CouleurVetement.BLANC, EtatVetement.PARFAIT_ETAT, Genre.MIXTE, "Veja");
        annonce(lea, "Veste en jean", "Veste oversize délavée.",
                "27", TypeVetement.MANTEAU, TailleVetement.XL, CouleurVetement.BLEU, EtatVetement.BON_ETAT, Genre.MIXTE, null);

        // ---- des favoris ----
        utilisateurService.basculerFavori(alex.getId(), baskets);
        utilisateurService.basculerFavori(lea.getId(), jean);

        // ---- une commande complète : panier -> paiement -> livraison -> avis ----
        panierService.ajouter(lea.getId(), jean);
        List<Commande> commandes = commandeService.passerCommande(lea.getId());
        Long idCommande = commandes.get(0).getId();
        commandeService.avancerStatut(idCommande, alex.getId()); // en préparation
        commandeService.avancerStatut(idCommande, alex.getId()); // expédiée
        commandeService.avancerStatut(idCommande, alex.getId()); // livrée
        AvisForm avis = new AvisForm();
        avis.setNote(5);
        avis.setCommentaire("Jean conforme à la description, envoyé super vite. Merci !");
        avisService.laisserAvis(idCommande, lea.getId(), avis);

        // ---- une commande en cours pour voir la frise de suivi ----
        panierService.ajouter(alex.getId(), baskets);
        Long idCommande2 = commandeService.passerCommande(alex.getId()).get(0).getId();
        commandeService.avancerStatut(idCommande2, sami.getId()); // en préparation

        log.info("Données de démo créées. Connexion possible avec alex@vint.fr / {}", MDP_DEMO);
    }

    /**
     * Crée un compte puis remplit ses paramètres
     *
     * @param nom     pseudo
     * @param email   email
     * @param ville   ville
     * @param adresse adresse de livraison
     * @param bio     bio (peut être null)
     * @return l'utilisateur créé
     */
    private UtilisateurPublic creerCompte(String nom, String email, String ville, String adresse, String bio) {
        InscriptionDTO dto = new InscriptionDTO();
        dto.setNom(nom);
        dto.setEmail(email);
        dto.setMotDePasse(MDP_DEMO);
        dto.setConfirmationMotDePasse(MDP_DEMO);
        UtilisateurPublic u = utilisateurService.inscrire(dto);

        ParametresForm p = new ParametresForm();
        p.setNom(nom);
        p.setVille(ville);
        p.setAdresse(adresse);
        p.setBio(bio);
        utilisateurService.modifierParametres(u.getId(), p);
        return u;
    }

    /**
     * Crée une annonce de démo (sans photo)
     *
     * @param vendeur     le vendeur
     * @param titre       titre
     * @param description description
     * @param prix        prix en texte ("25") pour éviter les arrondis de double
     * @param type        catégorie
     * @param taille      taille
     * @param couleur     couleur
     * @param etat        état
     * @param genre       rayon
     * @param marque      marque ou null
     * @return l'id de l'annonce créée
     */
    private long annonce(UtilisateurPublic vendeur, String titre, String description, String prix, TypeVetement type, TailleVetement taille, CouleurVetement couleur, EtatVetement etat, Genre genre, String marque) {
        AnnonceForm f = new AnnonceForm();
        f.setTitre(titre);
        f.setDescription(description);
        f.setPrix(new BigDecimal(prix));
        f.setType(type);
        f.setTaille(taille);
        f.setCouleur(couleur);
        f.setEtat(etat);
        f.setGenre(genre);
        f.setMarque(marque);
        return annonceService.creer(vendeur.getId(), f, null).getId();
    }
}

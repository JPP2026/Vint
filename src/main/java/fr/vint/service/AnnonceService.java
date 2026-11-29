package fr.vint.service;

import fr.vint.dto.AnnonceForm;
import fr.vint.exception.RessourceIntrouvableException;
import fr.vint.model.*;
import fr.vint.repository.AnnonceRepository;
import fr.vint.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Gère la logique métier des annonces : recherche, publication, modification et suppression
 */
@Service
public class AnnonceService {

    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final StockageImageService stockageImageService;

    /**
     * Constructeur
     * @param annonceRepository repo des annonces
     * @param utilisateurRepository repo des utilisateurs (pour retrouver le vendeur)
     * @param stockageImageService service des photos
     */
    public AnnonceService(AnnonceRepository annonceRepository, UtilisateurRepository utilisateurRepository, StockageImageService stockageImageService) {
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.stockageImageService = stockageImageService;
    }

    /**
     * Fct qui va récupèrer une annonce par son id
     * @param id l'id
     * @return l'annonce
     * @throws RessourceIntrouvableException si elle n'existe pas
     */
    @Transactional(readOnly = true)
    public Annonce getAnnonce(Long id) {
        return annonceRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Annonce " + id + " introuvable"));
    }

    /**
     * Fct qui va retourner toutes les annonces d'un vendeur (vendues ou non)
     * @param vendeurId id du vendeur
     * @return ses annonces
     */
    @Transactional(readOnly = true)
    public List<Annonce> annoncesDuVendeur(Long vendeurId) {
        return annonceRepository.findByVendeurOrderByDatePublicationDesc(trouverVendeur(vendeurId));
    }

    /**
     * Les annonces encore en vente d'un vendeur (page publique du vendeur).
     * @param vendeurId id du vendeur
     * @return ses annonces disponibles
     */
    @Transactional(readOnly = true)
    public List<Annonce> annoncesDisponiblesDuVendeur(Long vendeurId) {
        return annonceRepository.findByVendeurAndStatutOrderByDatePublicationDesc(
                trouverVendeur(vendeurId), StatutAnnonce.DISPONIBLE);
    }

    /**
     * Publie une nouvelle annonce
     * @param vendeurId id du vendeur
     * @param form données du formulaire
     * @param photo fichier photo 
     * @return l'annonce créée
     */
    @Transactional
    public Annonce creer(Long vendeurId, AnnonceForm form, MultipartFile photo) {
        Annonce annonce = new Annonce();
        form.copierDans(annonce);
        annonce.setVendeur(trouverVendeur(vendeurId));
        annonce.setPhoto(stockageImageService.enregistrer(photo));
        return annonceRepository.save(annonce);
    }

    /**
     * Retrouve le vendeur ou lève une erreur
     * @param vendeurId id du vendeur
     * @return l'utilisateur
     */
    private Utilisateur trouverVendeur(Long vendeurId) {
        return utilisateurRepository.findById(vendeurId).orElseThrow(() -> new RessourceIntrouvableException("Vendeur " + vendeurId + " introuvable"));
    }
}

package fr.vint.service;

import fr.vint.dto.AvisForm;
import fr.vint.exception.VintException;
import fr.vint.model.Avis;
import fr.vint.model.Commande;
import fr.vint.model.StatutCommande;
import fr.vint.repository.AvisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logique métier des avis sur les vendeurs
 */
@Service
public class AvisService {

    private final AvisRepository avisRepository;
    private final CommandeService commandeService;

    /**
     * @param avisRepository  repo des avis
     * @param commandeService service des commandes (pour vérifier la commande)
     */
    public AvisService(AvisRepository avisRepository, CommandeService commandeService) {
        this.avisRepository = avisRepository;
        this.commandeService = commandeService;
    }

    /**
     * Laisse un avis sur le vendeur d'une commande
     * Règles : être l'acheteur, commande livrée, un seul avis par commande
     *
     * @param commandeId id de la commande
     * @param auteurId   id de l'utilisateur connecté
     * @param form       note + commentaire
     * @return l'avis créé
     * @throws VintException si une règle n'est pas respectée
     */
    @Transactional
    public Avis laisserAvis(Long commandeId, Long auteurId, AvisForm form) {
        Commande commande = commandeService.getCommande(commandeId, auteurId);

        if (!commande.getAcheteur().getId().equals(auteurId)) {
            throw new VintException("Seul l'acheteur peut laisser un avis");
        }
        if (commande.getStatut() != StatutCommande.LIVREE) {
            throw new VintException("Tu pourras noter le vendeur une fois la commande livrée");
        }
        if (avisRepository.existsByCommande_Id(commandeId)) {
            throw new VintException("Tu as déjà laissé un avis pour cette commande");
        }

        String commentaire = form.getCommentaire() == null ? null : form.getCommentaire().trim();
        Avis avis = avisRepository.save(new Avis(commande, form.getNote(), commentaire));
        commande.setAvis(avis); // on garde l'objet en mémoire cohérent des deux côtés du 1-1
        return avis;
    }

    /**
     * Les avis reçus par un vendeur
     *
     * @param vendeurId id du vendeur
     * @return la liste des avis
     */
    @Transactional(readOnly = true)
    public List<Avis> avisRecus(Long vendeurId) {
        return avisRepository.findByVendeur_IdOrderByDateAvisDesc(vendeurId);
    }
}

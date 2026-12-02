package fr.vint.api;

import fr.vint.exception.VintException;
import fr.vint.model.Annonce;
import fr.vint.service.AnnonceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * API REST avec le CRUD complet sur les annonces, testable avec Bruno
 */
@RestController
@RequestMapping("/api/v1/annonces")
public class AnnonceRestController {

    private final AnnonceService annonceService;

    /**
     * @param annonceService service des annonces (le même que pour le site)
     */
    public AnnonceRestController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    /**
     * Liste toutes les annonces, ou cherche dans les annonces disponibles si q est donné
     *
     * @param q texte à chercher (facultatif)
     * @return 200 + la liste en JSON
     */
    @GetMapping
    public List<AnnonceApiDTO> lister(@RequestParam(required = false) String q) {
        List<Annonce> annonces = (q == null || q.isBlank()) ? annonceService.listerToutes() : annonceService.rechercher(q, null, null, null, "recent");
        return annonces.stream().map(AnnonceApiDTO::depuis).toList();
    }

    /**
     * Une annonce par son id
     * Si elle n'existe pas, le service lève RessourceIntrouvableException → 404
     *
     * @param id id de l'annonce
     * @return 200 + l'annonce
     */
    @GetMapping("/{id}")
    public AnnonceApiDTO lire(@PathVariable Long id) {
        return AnnonceApiDTO.depuis(annonceService.getAnnonce(id));
    }

    /**
     * Crée une annonce
     *
     * @param dto le JSON reçu
     * @return 201 + l'annonce créée
     */
    @PostMapping
    public ResponseEntity<AnnonceApiDTO> creer(@Valid @RequestBody AnnonceApiDTO dto) {
        if (dto.vendeurId() == null) {
            throw new VintException("Le champ vendeurId est obligatoire");
        }
        Annonce creee = annonceService.creer(dto.vendeurId(), dto.versFormulaire(), null);
        return ResponseEntity.created(URI.create("/api/v1/annonces/" + creee.getId())).body(AnnonceApiDTO.depuis(creee));
    }

    /**
     * Modifie une annonce
     *
     * @param id  id de l'annonce
     * @param dto le JSON reçu
     * @return 200 + l'annonce modifiée
     */
    @PutMapping("/{id}")
    public AnnonceApiDTO modifier(@PathVariable Long id, @Valid @RequestBody AnnonceApiDTO dto) {
        return AnnonceApiDTO.depuis(annonceService.modifierViaApi(id, dto.versFormulaire()));
    }

    /**
     * Supprime une annonce
     *
     * @param id id de l'annonce
     * @return 204 No Content (pas de corps de réponse)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        annonceService.supprimerViaApi(id);
        return ResponseEntity.noContent().build();
    }
}

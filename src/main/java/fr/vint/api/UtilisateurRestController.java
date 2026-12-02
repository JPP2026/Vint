package fr.vint.api;

import fr.vint.dto.UtilisateurPublic;
import fr.vint.service.UtilisateurService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Petit endpoint en lecture seule pour lister les utilisateurs
 */
@RestController
@RequestMapping("/api/v1/utilisateurs")
public class UtilisateurRestController {

    private final UtilisateurService utilisateurService;

    /**
     * @param utilisateurService service des utilisateurs
     */
    public UtilisateurRestController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * @return la liste des utilisateurs (version publique)
     */
    @GetMapping
    public List<UtilisateurPublic> lister() {
        return utilisateurService.listerPublics();
    }
}

package fr.vint.api;

import fr.vint.exception.RessourceIntrouvableException;
import fr.vint.exception.VintException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transforme les exceptions de l'API en réponses JSON propres avec le bon code HTTP au lieu de la page d'erreur HTML de Spring
 * Limité au package fr.vint.api pour ne pas toucher aux pages du site
 */
@RestControllerAdvice(basePackages = "fr.vint.api")
public class ApiErreurHandler {

    /**
     * 404 quand l'objet demandé n'existe pas.
     *
     * @param e l'exception
     * @return {"erreur": "..."} avec le statut 404
     */
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, Object>> introuvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * 409 Conflict quand une règle métier bloque
     *
     * @param e l'exception
     * @return {"erreur": "..."} avec le statut 409
     */
    @ExceptionHandler(VintException.class)
    public ResponseEntity<Map<String, Object>> regleMetier(VintException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * 400 quand le JSON ne respecte pas les annotations de validation
     * On renvoie la liste des champs en erreur pour aider celui qui appelle l'API
     *
     * @param e l'exception levée par @Valid
     * @return {"erreur": "...", "champs": {"titre": "..."}} avec le statut 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(err -> champs.put(err.getField(), err.getDefaultMessage()));
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("statut", 400);
        corps.put("erreur", "Données invalides");
        corps.put("champs", champs);
        return ResponseEntity.badRequest().body(corps);
    }

    /**
     * 400 quand le JSON est mal formé ou qu'une valeur d'enum n'existe pas
     *
     * @param e l'exception de Jackson
     * @return {"erreur": "..."} avec le statut 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonIllisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "JSON invalide ou valeur inconnue dans un des champs");
    }

    /**
     * Construit le corps JSON de l'erreur
     *
     * @param statut  code HTTP
     * @param message message d'erreur
     * @return la réponse
     */
    private ResponseEntity<Map<String, Object>> reponse(HttpStatus statut, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("statut", statut.value());
        corps.put("erreur", message);
        return ResponseEntity.status(statut).body(corps);
    }
}

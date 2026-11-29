package fr.vint.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Intercepteur qui protège les pages réservées aux utilisateurs connectés (panier, favoris, publier une annonce etc..)
 */
@Component
public class ConnexionInterceptor implements HandlerInterceptor {

    /** Nom de l'attribut de session où on range l'UtilisateurPublic connecté. */
    public static final String UTILISATEUR_SESSION = "utilisateur";

    /**
     * Vérifie qu'un utilisateur est connecté
     *
     * @param request  la requête HTTP
     * @param response la réponse HTTP
     * @param handler  le controller qui devait être appelé
     * @return true pour laisser passer, false si on a redirigé vers /login
     * @throws Exception si la redirection échoue
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false); //vérifie si une session existe, si non ne crée rien
        if (session != null && session.getAttribute(UTILISATEUR_SESSION) != null) {
            return true; // connecté -> continue vers le controller
        }
        // pas connecté -> page de connexion avec un petit message
        response.sendRedirect(request.getContextPath() + "/login?requis");
        return false;
    }
}

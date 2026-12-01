package fr.vint.controller;

import java.net.URI;

/**
 * Petite classe utilitaire pour renvoyer l'utilisateur sur la page d'où il vient
 */
public final class Redirections {

    /** Classe utilitaire : pas d'instance. */
    private Redirections() {
    }

    /**
     * Construit le "redirect:..." vers la page précédente.
     *
     * @param referer valeur de l'en-tête Referer 
     * @param parDefaut page de secours si on ne peut pas utiliser le referer
     * @return une chaîne "redirect:/..." à renvoyer depuis un controller
     */
    public static String versPagePrecedente(String referer, String parDefaut) {
        if (referer == null) {
            return "redirect:" + parDefaut;
        }
        try {
            URI uri = URI.create(referer);
            String chemin = uri.getRawPath();
            if (chemin == null || !chemin.startsWith("/") || chemin.startsWith("//")) {
                return "redirect:" + parDefaut;
            }
            String query = uri.getRawQuery();
            return "redirect:" + chemin + (query != null ? "?" + query : "");
        } catch (IllegalArgumentException e) {
            return "redirect:" + parDefaut;
        }
    }
}

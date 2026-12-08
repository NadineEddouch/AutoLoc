package tn.esprit.autoloc.exception;
// Chap 5: Question 3+4
// Atelier 11 - Question 1 : Constructeur générique pour tout type d'attribut
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String ressource, String id) {
        super(ressource + " introuvable avec l'identifiant " + id);
    }

    public ResourceNotFoundException(String ressource, String attribut, String valeur) {
        super(ressource + " introuvable avec " + attribut + " = " + valeur);
    }
}
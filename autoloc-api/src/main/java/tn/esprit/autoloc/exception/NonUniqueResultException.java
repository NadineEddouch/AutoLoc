package tn.esprit.autoloc.exception;

// Atelier 11 - Question 2 : Exception pour les résultats multiples
public class NonUniqueResultException extends RuntimeException {
    public NonUniqueResultException(String ressource, String attribut, String valeur) {
        super("Plusieurs " + ressource + " trouvés avec " + attribut + " = " + valeur);
    }
}

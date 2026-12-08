package school.coda.stream.data;

import java.util.List;

/**
 * Une ligne du registre des enfants : celui qui décide qui recevra un cadeau... ou un morceau de charbon.
 *
 * @param sagesse score de sagesse de 0 à 100
 */
public record Enfant(String prenom, String nom, String ville, String pays, int sagesse, List<String> souhaits) {

    public static final int SEUIL_DE_SAGESSE = 50;

    public Enfant {
        souhaits = List.copyOf(souhaits);
    }

    public boolean estSage() {
        return sagesse >= SEUIL_DE_SAGESSE;
    }

    public String nomComplet() {
        return prenom + " " + nom;
    }
}

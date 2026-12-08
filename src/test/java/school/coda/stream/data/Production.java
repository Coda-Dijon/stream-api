package school.coda.stream.data;

import java.time.LocalDate;

/**
 * Une production d'un lutin : un lot de jouets fabriqués le même jour.
 *
 * @param qualite note de qualité de 1 (bof) à 5 (digne du traîneau)
 */
public record Production(String jouet, Categorie categorie, int quantite, int qualite, LocalDate date) {

    /** Score d'une production, comme au chapitre 5 : quantité × qualité. */
    public int score() {
        return quantite * qualite;
    }
}

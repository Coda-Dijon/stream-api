package school.coda.stream.data;

import java.util.List;
import java.util.stream.IntStream;

/**
 * États d'une zone, déduits d'une séquence de 3 températures successives (chapitres 8 et 9).
 */
public enum EtatZone {
    DORMANT,
    REVEIL,
    OUVERTURE,
    STABLE,
    DANGER;

    /**
     * Règles des lutins :
     * <ul>
     *     <li>Constante : toutes les valeurs ≤ 0 → DORMANT, toutes les valeurs > 0 → STABLE</li>
     *     <li>Croissance stricte : delta (max - min) ≤ 10 → REVEIL, sinon OUVERTURE</li>
     *     <li>Chute brutale : première valeur positive et dernière ≤ première - 6 → DANGER</li>
     *     <li>Sinon → STABLE</li>
     * </ul>
     */
    public static EtatZone depuis(List<Integer> sequence) {
        if (sequence.size() != 3) {
            throw new IllegalArgumentException("Une séquence contient exactement 3 mesures : " + sequence);
        }
        int premiere = sequence.getFirst();
        int derniere = sequence.getLast();

        if (sequence.stream().distinct().count() == 1) {
            return premiere <= 0 ? DORMANT : STABLE;
        }
        if (estStrictementCroissante(sequence)) {
            int delta = derniere - premiere;
            return delta <= 10 ? REVEIL : OUVERTURE;
        }
        if (premiere > 0 && derniere <= premiere - 6) {
            return DANGER;
        }
        return STABLE;
    }

    private static boolean estStrictementCroissante(List<Integer> sequence) {
        return IntStream.range(1, sequence.size())
            .allMatch(i -> sequence.get(i) > sequence.get(i - 1));
    }
}

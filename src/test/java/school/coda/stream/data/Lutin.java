package school.coda.stream.data;

import java.util.ArrayList;
import java.util.List;

/**
 * @param anciennete nombre d'années passées à l'atelier du Père Noël
 */
public record Lutin(String nom, Atelier atelier, int anciennete, List<Production> productions) {

    public Lutin {
        productions = List.copyOf(productions);
    }

    public Lutin(String nom, Atelier atelier, int anciennete) {
        this(nom, atelier, anciennete, List.of());
    }

    public Lutin produit(Production production) {
        var nouvelles = new ArrayList<>(productions);
        nouvelles.add(production);
        return new Lutin(nom, atelier, anciennete, nouvelles);
    }

    /** Score total du lutin : somme des scores (quantité × qualité) de ses productions. */
    public int score() {
        return productions.stream().mapToInt(Production::score).sum();
    }

    public boolean aProduit() {
        return !productions.isEmpty();
    }
}

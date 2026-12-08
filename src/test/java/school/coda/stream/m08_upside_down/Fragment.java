package school.coda.stream.m08_upside_down;

import java.util.List;

/**
 * Un objet de la mémoire de l'Upside Down. Chaque fragment peut contenir d'autres fragments ({@code children}) :
 * la mémoire forme un arbre dont la racine est le cœur de l'Upside Down.
 */
public record Fragment(
    String id,
    TypeFragment type,
    String name,
    double instability,
    boolean weakness,
    List<Fragment> children
) {
    public Fragment {
        children = children == null ? List.of() : List.copyOf(children);
    }
}

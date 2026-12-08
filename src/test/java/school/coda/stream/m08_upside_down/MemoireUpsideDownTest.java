package school.coda.stream.m08_upside_down;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static java.util.stream.Collectors.averagingDouble;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.partitioningBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.within;

/**
 * Module 8 — Real world : la mémoire de l'Upside Down.
 * <p>
 * Les lutins ont extrait un fragment de la mémoire de l'Upside Down ({@code memoire-upside-down.json}) :
 * 533 objets imbriqués récursivement. Le cœur contient Vecna, le Mind Flayer et d'autres entités, qui contiennent
 * des processus, des fragments, des nœuds mémoire... Quelque part, une faille est cachée.
 * <p>
 * Une requête plate ne suffit plus : il faut combiner la <strong>récursion</strong> et les flux.
 * Commence par implémenter {@link #tousLesFragments(Fragment)} : la plupart des tests en dépendent.
 * <p>
 * Une fois au vert : combien de fois parcours-tu l'arbre complet ? Que se passerait-il avec des millions d'objets
 * (comme au chapitre 23) ? Comment éviter de le reparcourir à chaque requête ?
 */
class MemoireUpsideDownTest {

    private static Fragment coeur;

    @BeforeAll
    static void chargerLaMemoire() throws IOException {
        var mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        try (InputStream memoire = MemoireUpsideDownTest.class.getClassLoader().getResourceAsStream("memoire-upside-down.json")) {
            coeur = mapper.readValue(memoire, Fragment.class);
        }
    }

    @Test
    @DisplayName("Aplatir toute la mémoire")
    void aplatirLaMemoire() {
        assertThat(tousLesFragments(coeur).count()).isEqualTo(533);
    }

    @Test
    @DisplayName("Combien de Démogorgons rôdent dans la mémoire ?")
    void compterLesDemogorgons() {
        long demogorgons = 0;

        assertThat(demogorgons).isEqualTo(7);
    }

    @Test
    @DisplayName("Cartographier la mémoire : nombre de fragments par type")
    void compterParType() {
        Map<TypeFragment, Long> parType = Map.of();

        assertThat(parType).containsOnly(
            entry(TypeFragment.CORE, 1L),
            entry(TypeFragment.ENTITY, 58L),
            entry(TypeFragment.PROCESS, 43L),
            entry(TypeFragment.FRAGMENT, 208L),
            entry(TypeFragment.MEMORY_NODE, 222L),
            entry(TypeFragment.GLITCH, 1L)
        );
    }

    @Test
    @DisplayName("Identifier les faiblesses (weakness), triées par identifiant")
    void identifierLesFaiblesses() {
        List<String> faiblesses = List.of();

        assertThat(faiblesses).hasSize(16).startsWith("ENT-023", "ENT-031").endsWith("MEM-198", "MEM-FLAW");
    }

    @Test
    @DisplayName("Le nœud le plus connecté : celui qui a le plus d'enfants directs")
    void leNoeudLePlusConnecte() {
        Fragment plusConnecte = coeur;

        assertThat(plusConnecte.name()).isEqualTo("Vigne 20");
        assertThat(plusConnecte.children()).hasSize(6);
    }

    @Test
    @DisplayName("L'instabilité moyenne de chaque type de fragment")
    void instabiliteMoyenneParType() {
        Map<TypeFragment, Double> moyennes = Map.of();

        assertThat(moyennes.get(TypeFragment.ENTITY)).isCloseTo(0.5372, within(0.0001));
        assertThat(moyennes.get(TypeFragment.PROCESS)).isCloseTo(0.4453, within(0.0001));
        assertThat(moyennes.get(TypeFragment.FRAGMENT)).isCloseTo(0.4706, within(0.0001));
        assertThat(moyennes.get(TypeFragment.MEMORY_NODE)).isCloseTo(0.5181, within(0.0001));
    }

    @Test
    @DisplayName("Les 5 fragments les plus instables (hors CORE et GLITCH), puis par identifiant en cas d'égalité")
    void lesPlusInstables() {
        List<String> plusInstables = List.of();

        assertThat(plusInstables).containsExactly("VECNA", "FRG-030", "MEM-013", "ENT-047", "FRG-139");
    }

    @Test
    @DisplayName("Fragments critiques (instabilité ≥ 0.8) contre fragments sous contrôle")
    void fragmentsCritiques() {
        Map<Boolean, Long> critiques = Map.of(true, 0L, false, 0L);

        assertThat(critiques).containsOnly(entry(true, 91L), entry(false, 442L));
    }

    @Test
    @DisplayName("La taille de l'emprise de Vecna (Vecna compris)")
    void empriseDeVecna() {
        long emprise = 0;

        assertThat(emprise).isEqualTo(84);
    }

    @Test
    @DisplayName("La profondeur de la mémoire (la racine compte pour un niveau)")
    void profondeurDeLaMemoire() {
        assertThat(profondeur(coeur)).isEqualTo(7);
    }

    @Test
    @DisplayName("Chapitre 23 : trouver la faille et le chemin pour l'atteindre depuis le cœur")
    void trouverLaFaille() {
        Fragment faille = coeur;

        assertThat(faille.id()).isEqualTo("MEM-FLAW");
        assertThat(cheminVers(coeur, faille.id())).contains(
            List.of("UD-CORE", "VECNA", "FRG-023", "FRG-026", "MEM-029", "FRG-030", "MEM-FLAW")
        );
        assertThat(cheminVers(coeur, "ELEVEN")).isEmpty();
    }

    /**
     * 💡 Le fragment lui-même, suivi de tous les fragments de ses enfants (récursivement).
     * Stream.concat + flatMap, ou mapMulti.
     */
    static Stream<Fragment> tousLesFragments(Fragment racine) {
        throw new UnsupportedOperationException("À implémenter");
    }

    /**
     * 💡 1 + la profondeur maximale des enfants (0 s'il n'y en a pas).
     */
    static int profondeur(Fragment fragment) {
        throw new UnsupportedOperationException("À implémenter");
    }

    /**
     * 💡 Si le fragment est la cible : le chemin est [son id].
     * Sinon : chercher un chemin dans les enfants (Optional::stream + findFirst), puis y ajouter l'id du fragment en tête.
     */
    static Optional<List<String>> cheminVers(Fragment depuis, String idCible) {
        throw new UnsupportedOperationException("À implémenter");
    }
}

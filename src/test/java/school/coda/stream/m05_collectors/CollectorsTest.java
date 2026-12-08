package school.coda.stream.m05_collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Atelier;
import school.coda.stream.data.Cadeau;
import school.coda.stream.data.Enfant;
import school.coda.stream.data.Lutin;
import school.coda.stream.data.Production;

import java.util.Arrays;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.averagingInt;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.filtering;
import static java.util.stream.Collectors.flatMapping;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.maxBy;
import static java.util.stream.Collectors.minBy;
import static java.util.stream.Collectors.partitioningBy;
import static java.util.stream.Collectors.summingInt;
import static java.util.stream.Collectors.teeing;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.within;
import static school.coda.stream.data.PoleNord.HOTTE;
import static school.coda.stream.data.PoleNord.LUTINS;
import static school.coda.stream.data.PoleNord.REGISTRE;
import static school.coda.stream.data.Signaux.MORSE_UPSIDE_DOWN;

/**
 * Module 5 — Les Collectors.
 * <p>
 * {@code collect(Collector)} est l'opération terminale la plus puissante : elle accumule les éléments
 * dans une structure (chaîne, Map, ensemble...). La classe {@link Collectors} fournit des collectors
 * <strong>composables</strong> : {@code groupingBy} et {@code partitioningBy} acceptent un collector « aval »
 * (downstream) appliqué à chaque groupe ({@code counting}, {@code mapping}, {@code summingInt}, {@code maxBy}...).
 * <p>
 * Astuce : importe statiquement les méthodes de {@code Collectors} pour garder des requêtes lisibles.
 */
class CollectorsTest {

    @Test
    @DisplayName("joining : présenter l'équipe d'ElfCloud")
    void presenterLEquipeElfCloud() {
        // 💡 joining(séparateur, préfixe, suffixe)
        String equipe = "";

        assertThat(equipe).isEqualTo("ElfCloud : Myrtille, Biscuit, Pixel.");
    }

    @Test
    @DisplayName("toMap : l'ancienneté de chaque lutin")
    void ancienneteParLutin() {
        Map<String, Integer> anciennetes = Map.of();

        assertThat(anciennetes).hasSize(12).contains(entry("Houx", 42), entry("Pixel", 1));
    }

    @Test
    @DisplayName("toMap avec fusion : la quantité totale produite par jouet, triée par nom")
    void quantiteParJouet() {
        // 💡 Sans fonction de fusion, toMap lève une IllegalStateException sur une clé en double !
        //    toMap(clé, valeur, fusion, TreeMap::new)
        Map<String, Integer> quantites = new TreeMap<>();

        assertThat(quantites)
            .containsEntry("Ours polaire", 53)
            .containsEntry("Robot Wall-U", 15)
            .containsEntry("Traîneau miniature", 20);
        assertThat(quantites.keySet()).first().isEqualTo("Détecteur de portail");
    }

    @Test
    @DisplayName("groupingBy + counting : combien d'enfants par pays ?")
    void enfantsParPays() {
        Map<String, Long> parPays = Map.of();

        assertThat(parPays).containsOnly(
            entry("France", 6L), entry("Belgique", 2L), entry("Suisse", 2L), entry("Canada", 2L), entry("États-Unis", 3L)
        );
    }

    @Test
    @DisplayName("groupingBy + mapping : les prénoms par ville")
    void prenomsParVille() {
        Map<String, List<String>> parVille = Map.of();

        assertThat(parVille.get("Hawkins")).containsExactly("Will", "Max", "Dustin");
        assertThat(parVille.get("Dijon")).containsExactly("Lucas", "Hugo", "Adam");
    }

    @Test
    @DisplayName("groupingBy + summingInt : le score total de chaque atelier")
    void scoreParAtelier() {
        Map<Atelier, Integer> scores = Map.of();

        assertThat(scores).containsOnly(
            entry(Atelier.JOUETS, 391),
            entry(Atelier.EMBALLAGE, 190),
            entry(Atelier.TRAINEAU, 136),
            entry(Atelier.ELFCLOUD, 41),
            entry(Atelier.LABO_DIMENSIONNEL, 181)
        );
    }

    @Test
    @DisplayName("Chapitre 5 : le top 3 des lutins de chaque atelier")
    void top3ParAtelier() {
        // 💡 collectingAndThen(collector, finisseur) : on collecte le groupe, puis on le retravaille
        Map<Atelier, List<String>> top3 = Map.of();

        assertThat(top3.get(Atelier.JOUETS)).containsExactly("Tiko", "Cannelle", "Luma");
        assertThat(top3.get(Atelier.EMBALLAGE)).containsExactly("Flocon", "Givre");
        assertThat(top3.get(Atelier.ELFCLOUD)).containsExactly("Myrtille", "Biscuit", "Pixel");
    }

    @Test
    @DisplayName("partitioningBy : cadeau ou charbon ?")
    void cadeauOuCharbon() {
        // 💡 partitioningBy produit toujours deux clés : true et false
        Map<Boolean, List<String>> verdict = Map.of(true, List.of(), false, List.of());

        assertThat(verdict.get(true)).hasSize(11);
        assertThat(verdict.get(false)).containsExactly("Emma", "Hugo", "Gabriel", "Zoé");
    }

    @Test
    @DisplayName("groupingBy + maxBy : l'enfant le plus sage de chaque pays")
    void plusSageParPays() {
        // 💡 maxBy renvoie un Optional : collectingAndThen(maxBy(...), optional -> ...)
        Map<String, String> plusSages = Map.of();

        assertThat(plusSages).containsOnly(
            entry("France", "Inès"), entry("Belgique", "Noah"), entry("Suisse", "Mila"),
            entry("Canada", "Chloé"), entry("États-Unis", "Will")
        );
    }

    @Test
    @DisplayName("groupingBy + TreeMap + filtering : le nombre d'enfants sages par pays, trié")
    void enfantsSagesParPaysTries() {
        // 💡 groupingBy(classifieur, fabriqueDeMap, aval) ; filtering(prédicat, aval)
        Map<String, Long> sagesParPays = new TreeMap<>();

        assertThat(sagesParPays.keySet()).containsExactly("Belgique", "Canada", "France", "Suisse", "États-Unis");
        assertThat(sagesParPays.values()).containsExactly(2L, 1L, 3L, 2L, 3L);
    }

    @Test
    @DisplayName("groupingBy + flatMapping : les souhaits différents de chaque pays")
    void souhaitsParPays() {
        Map<String, Set<String>> souhaits = Map.of();

        assertThat(souhaits.get("États-Unis")).containsExactlyInAnyOrder(
            "Talkie-walkie", "Guirlande alphabet", "Rennes en bois", "Détecteur de portail"
        );
    }

    @Test
    @DisplayName("groupingBy + averagingInt : l'ancienneté moyenne par atelier")
    void ancienneteMoyenneParAtelier() {
        Map<Atelier, Double> moyennes = Map.of();

        assertThat(moyennes.get(Atelier.TRAINEAU)).isEqualTo(25.0);
        assertThat(moyennes.get(Atelier.LABO_DIMENSIONNEL)).isEqualTo(26.5);
        assertThat(moyennes.get(Atelier.ELFCLOUD)).isCloseTo(3.33, within(0.01));
    }

    @Test
    @DisplayName("teeing : le plus jeune et le plus ancien des lutins, en un seul passage")
    void teeingPlusJeuneEtPlusAncien() {
        // 💡 teeing(collector1, collector2, fusion) envoie chaque élément aux deux collectors
        String extremes = "";

        assertThat(extremes).isEqualTo("Pixel → Houx");
    }

    @Test
    @DisplayName("summarizingInt : le manifeste de vol de la hotte")
    void manifesteDeVol() {
        IntSummaryStatistics manifeste = new IntSummaryStatistics();

        assertThat(manifeste.getCount()).isEqualTo(8);
        assertThat(manifeste.getMin()).isEqualTo(500);
        assertThat(manifeste.getMax()).isEqualTo(3300);
        assertThat(manifeste.getSum()).isEqualTo(11_000);
    }

    @Test
    @DisplayName("Chapitre 16 : décoder un message en morse de l'Upside Down")
    void decoderLeMorse() {
        String message = "*~**/*/***//*~**/**~/~/**/~*/***//***~/*/**/*~**/*~**/*/~*/~";

        assertThat(decoderMorse(message)).isEqualTo("LES LUTINS VEILLENT");
    }

    static String decoderMorse(String message) {
        // 💡 1. Inverser la table MORSE_UPSIDE_DOWN (code → lettre) avec toMap
        //    2. Découper les mots (//), puis les lettres (/), et recoller avec joining
        throw new UnsupportedOperationException("À implémenter");
    }
}

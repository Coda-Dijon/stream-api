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
    @DisplayName("Présenter l'équipe d'ElfCloud")
    void presenterLEquipeElfCloud() {
        String equipe = LUTINS.stream()
            .filter(lutin -> lutin.atelier() == Atelier.ELFCLOUD)
            .map(Lutin::nom)
            .collect(joining(", ", "ElfCloud : ", "."));

        assertThat(equipe).isEqualTo("ElfCloud : Myrtille, Biscuit, Pixel.");
    }

    @Test
    @DisplayName("L'ancienneté de chaque lutin")
    void ancienneteParLutin() {
        Map<String, Integer> anciennetes = LUTINS.stream().collect(toMap(Lutin::nom, Lutin::anciennete));

        assertThat(anciennetes).hasSize(12).contains(entry("Houx", 42), entry("Pixel", 1));
    }

    @Test
    @DisplayName("La quantité totale produite par jouet, triée par nom de jouet")
    void quantiteParJouet() {
        // 📝 Sans fonction de fusion, toMap lève une IllegalStateException sur une clé en double.
        Map<String, Integer> quantites = LUTINS.stream()
            .flatMap(lutin -> lutin.productions().stream())
            .collect(toMap(Production::jouet, Production::quantite, Integer::sum, TreeMap::new));

        assertThat(quantites)
            .containsEntry("Ours polaire", 53)
            .containsEntry("Robot Wall-U", 15)
            .containsEntry("Traîneau miniature", 20);
        assertThat(quantites.keySet()).first().isEqualTo("Détecteur de portail");
    }

    @Test
    @DisplayName("Combien d'enfants par pays ?")
    void enfantsParPays() {
        Map<String, Long> parPays = REGISTRE.stream().collect(groupingBy(Enfant::pays, counting()));

        assertThat(parPays).containsOnly(
            entry("France", 6L), entry("Belgique", 2L), entry("Suisse", 2L), entry("Canada", 2L), entry("États-Unis", 3L)
        );
    }

    @Test
    @DisplayName("Les prénoms par ville")
    void prenomsParVille() {
        Map<String, List<String>> parVille = REGISTRE.stream()
            .collect(groupingBy(Enfant::ville, mapping(Enfant::prenom, toList())));

        assertThat(parVille.get("Hawkins")).containsExactly("Will", "Max", "Dustin");
        assertThat(parVille.get("Dijon")).containsExactly("Lucas", "Hugo", "Adam");
    }

    @Test
    @DisplayName("Le score total de chaque atelier")
    void scoreParAtelier() {
        Map<Atelier, Integer> scores = LUTINS.stream().collect(groupingBy(Lutin::atelier, summingInt(Lutin::score)));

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
        Map<Atelier, List<String>> top3 = LUTINS.stream()
            .collect(groupingBy(Lutin::atelier, collectingAndThen(toList(), lutins -> lutins.stream()
                .sorted(Comparator.comparingInt(Lutin::score).reversed())
                .limit(3)
                .map(Lutin::nom)
                .toList())));

        assertThat(top3.get(Atelier.JOUETS)).containsExactly("Tiko", "Cannelle", "Luma");
        assertThat(top3.get(Atelier.EMBALLAGE)).containsExactly("Flocon", "Givre");
        assertThat(top3.get(Atelier.ELFCLOUD)).containsExactly("Myrtille", "Biscuit", "Pixel");
    }

    @Test
    @DisplayName("Cadeau ou charbon ?")
    void cadeauOuCharbon() {
        // 📝 partitioningBy produit toujours les deux clés true et false, même si l'une est vide.
        Map<Boolean, List<String>> verdict = REGISTRE.stream()
            .collect(partitioningBy(Enfant::estSage, mapping(Enfant::prenom, toList())));

        assertThat(verdict.get(true)).hasSize(11);
        assertThat(verdict.get(false)).containsExactly("Emma", "Hugo", "Gabriel", "Zoé");
    }

    @Test
    @DisplayName("L'enfant le plus sage de chaque pays")
    void plusSageParPays() {
        Map<String, String> plusSages = REGISTRE.stream()
            .collect(groupingBy(Enfant::pays, collectingAndThen(
                maxBy(Comparator.comparingInt(Enfant::sagesse)),
                plusSage -> plusSage.map(Enfant::prenom).orElseThrow())));

        assertThat(plusSages).containsOnly(
            entry("France", "Inès"), entry("Belgique", "Noah"), entry("Suisse", "Mila"),
            entry("Canada", "Chloé"), entry("États-Unis", "Will")
        );
    }

    @Test
    @DisplayName("Le nombre d'enfants sages par pays, trié par pays")
    void enfantsSagesParPaysTries() {
        // 📝 filtering (dans chaque groupe) ≠ filter (avant de grouper) : avec filter, un pays sans enfant sage
        //    disparaîtrait de la Map ; avec filtering, il y reste avec 0.
        Map<String, Long> sagesParPays = REGISTRE.stream()
            .collect(groupingBy(Enfant::pays, TreeMap::new, filtering(Enfant::estSage, counting())));

        assertThat(sagesParPays.keySet()).containsExactly("Belgique", "Canada", "France", "Suisse", "États-Unis");
        assertThat(sagesParPays.values()).containsExactly(2L, 1L, 3L, 2L, 3L);
    }

    @Test
    @DisplayName("Les souhaits différents de chaque pays")
    void souhaitsParPays() {
        Map<String, Set<String>> souhaits = REGISTRE.stream()
            .collect(groupingBy(Enfant::pays, flatMapping(enfant -> enfant.souhaits().stream(), toSet())));

        assertThat(souhaits.get("États-Unis")).containsExactlyInAnyOrder(
            "Talkie-walkie", "Guirlande alphabet", "Rennes en bois", "Détecteur de portail"
        );
    }

    @Test
    @DisplayName("L'ancienneté moyenne par atelier")
    void ancienneteMoyenneParAtelier() {
        Map<Atelier, Double> moyennes = LUTINS.stream()
            .collect(groupingBy(Lutin::atelier, averagingInt(Lutin::anciennete)));

        assertThat(moyennes.get(Atelier.TRAINEAU)).isEqualTo(25.0);
        assertThat(moyennes.get(Atelier.LABO_DIMENSIONNEL)).isEqualTo(26.5);
        assertThat(moyennes.get(Atelier.ELFCLOUD)).isCloseTo(3.33, within(0.01));
    }

    @Test
    @DisplayName("Le plus jeune et le plus ancien des lutins, en un seul passage sur le flux")
    void teeingPlusJeuneEtPlusAncien() {
        // 📝 teeing envoie chaque élément aux deux collectors, puis fusionne leurs résultats.
        String extremes = LUTINS.stream().collect(teeing(
            minBy(Comparator.comparingInt(Lutin::anciennete)),
            maxBy(Comparator.comparingInt(Lutin::anciennete)),
            (plusJeune, plusAncien) -> plusJeune.orElseThrow().nom() + " → " + plusAncien.orElseThrow().nom()));

        assertThat(extremes).isEqualTo("Pixel → Houx");
    }

    @Test
    @DisplayName("Le manifeste de vol de la hotte, en une seule collecte")
    void manifesteDeVol() {
        IntSummaryStatistics manifeste = HOTTE.stream().collect(Collectors.summarizingInt(Cadeau::poidsEnGrammes));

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
        Map<String, String> lettreParCode = MORSE_UPSIDE_DOWN.entrySet().stream()
            .collect(toMap(Map.Entry::getValue, lettre -> String.valueOf(lettre.getKey())));

        return Pattern.compile("//").splitAsStream(message)
            .map(mot -> Arrays.stream(mot.split("/"))
                .map(lettreParCode::get)
                .collect(joining()))
            .collect(joining(" "));
    }
}

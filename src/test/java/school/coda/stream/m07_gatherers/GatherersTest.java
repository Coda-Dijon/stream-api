package school.coda.stream.m07_gatherers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Cadeau;
import school.coda.stream.data.EtatZone;
import school.coda.stream.data.Releve;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;
import static school.coda.stream.data.EtatZone.DANGER;
import static school.coda.stream.data.EtatZone.DORMANT;
import static school.coda.stream.data.EtatZone.OUVERTURE;
import static school.coda.stream.data.EtatZone.REVEIL;
import static school.coda.stream.data.EtatZone.STABLE;
import static school.coda.stream.data.PoleNord.HOTTE;
import static school.coda.stream.data.PoleNord.RELEVES;
import static school.coda.stream.data.PoleNord.ZONES;
import static school.coda.stream.data.Signaux.GQS;

/**
 * Module 7 — Les Gatherers (Java 24+).
 * <p>
 * Les opérations intermédiaires historiques ({@code map}, {@code filter}...) traitent un élément à la fois.
 * Un {@link Gatherer} est une opération intermédiaire <strong>personnalisable</strong>, qui peut garder un état :
 * regrouper par fenêtres, cumuler, s'arrêter, émettre plusieurs éléments à la fin...
 * On l'utilise avec {@code stream.gather(...)}.
 * <p>
 * La classe {@link Gatherers} en fournit déjà quelques-uns : {@code windowFixed}, {@code windowSliding},
 * {@code fold}, {@code scan}, {@code mapConcurrent}.
 */
class GatherersTest {

    private static final Map<String, List<Integer>> TEMPERATURES_PAR_ZONE = RELEVES.stream()
        .collect(groupingBy(Releve::zone, LinkedHashMap::new, mapping(Releve::temperature, toList())));

    @Test
    @DisplayName("Découper les relevés du Lac gelé en séquences de 3 mesures")
    void fenetresFixes() {
        List<Integer> lacGele = TEMPERATURES_PAR_ZONE.get("Lac gelé");

        List<List<Integer>> sequences = lacGele.stream().gather(Gatherers.windowFixed(3)).toList();

        assertThat(sequences).containsExactly(List.of(-10, 0, 5), List.of(9, 5, -1));
    }

    @Test
    @DisplayName("Chapitre 9 : l'état de chaque zone, séquence après séquence")
    void etatsParZone() {
        Map<String, List<EtatZone>> etats = TEMPERATURES_PAR_ZONE.entrySet().stream()
            .collect(toMap(
                Map.Entry::getKey,
                zone -> zone.getValue().stream()
                    .gather(Gatherers.windowFixed(3))
                    .map(EtatZone::depuis)
                    .toList(),
                (premier, second) -> premier,
                LinkedHashMap::new));

        assertThat(etats).containsExactly(
            Map.entry("Atelier Nord", List.of(DORMANT, REVEIL)),
            Map.entry("Étable des rennes", List.of(STABLE, DANGER)),
            Map.entry("Forêt de sapins", List.of(REVEIL, STABLE)),
            Map.entry("Lac gelé", List.of(OUVERTURE, DANGER)),
            Map.entry("Labo dimensionnel", List.of(STABLE, DANGER))
        );
    }

    @Test
    @DisplayName("Chapitre 10 : les zones où un portail s'est ouvert (DANGER)")
    void zonesEnDanger() {
        List<String> zonesEnDanger = TEMPERATURES_PAR_ZONE.entrySet().stream()
            .filter(zone -> zone.getValue().stream()
                .gather(Gatherers.windowFixed(3))
                .map(EtatZone::depuis)
                .anyMatch(etat -> etat == DANGER))
            .map(Map.Entry::getKey)
            .toList();

        assertThat(zonesEnDanger).containsExactly("Étable des rennes", "Lac gelé", "Labo dimensionnel");
    }

    @Test
    @DisplayName("Suivre l'évolution du Lac gelé : chaque nouvelle mesure forme une nouvelle séquence avec les 2 précédentes")
    void fenetresGlissantes() {
        List<Integer> lacGele = TEMPERATURES_PAR_ZONE.get("Lac gelé");

        // 📝 windowSliding(3) : [a, b, c], [b, c, d], [c, d, e]...
        List<EtatZone> evolution = lacGele.stream()
            .gather(Gatherers.windowSliding(3))
            .map(EtatZone::depuis)
            .toList();

        assertThat(evolution).containsExactly(OUVERTURE, REVEIL, STABLE, DANGER);
    }

    @Test
    @DisplayName("Le poids du traîneau après chaque cadeau chargé")
    void poidsCumule() {
        // 📝 scan émet chaque résultat intermédiaire ; fold (test suivant) n'émet que le résultat final.
        List<Integer> poidsCumules = HOTTE.stream()
            .gather(Gatherers.scan(() -> 0, (total, cadeau) -> total + cadeau.poidsEnGrammes()))
            .toList();

        assertThat(poidsCumules).containsExactly(1_500, 2_000, 2_800, 4_000, 6_000, 6_500, 7_700, 11_000);
    }

    @Test
    @DisplayName("Combien de cadeaux avant de dépasser 5 kg ?")
    void cadeauxAvantSurcharge() {
        long chargeables = HOTTE.stream()
            .gather(Gatherers.scan(() -> 0, (total, cadeau) -> total + cadeau.poidsEnGrammes()))
            .takeWhile(poids -> poids <= 5_000)
            .count();

        assertThat(chargeables).isEqualTo(4);
    }

    @Test
    @DisplayName("Convertir un nombre GQS, version Gatherer")
    void foldGqs() {
        int valeur = "✦*0❄".chars()
            .mapToObj(symbole -> GQS.get((char) symbole))
            .gather(Gatherers.fold(() -> 0, (total, chiffre) -> total * 5 + chiffre))
            .findFirst()
            .orElseThrow();

        assertThat(valeur).isEqualTo(274);
    }

    @Test
    @DisplayName("Scanner les 5 zones en moins d'une seconde")
    void scannerLesZonesEnParallele() {
        Instant debut = Instant.now();

        // 🐞 Ce code fonctionne... mais il est trop lent. Accélère-le sans changer l'ordre des rapports.
        // 📝 mapConcurrent exécute la fonction sur des threads virtuels tout en conservant l'ordre des éléments.
        //    parallel() ne convient pas ici : il est fait pour du calcul (CPU), pas pour de l'attente (I/O).
        List<String> rapports = ZONES.stream()
            .gather(Gatherers.mapConcurrent(ZONES.size(), GatherersTest::scanner))
            .toList();

        Duration duree = Duration.between(debut, Instant.now());
        assertThat(rapports).containsExactly(
            "Atelier Nord : RAS", "Étable des rennes : RAS", "Forêt de sapins : RAS", "Lac gelé : RAS", "Labo dimensionnel : RAS"
        );
        assertThat(duree).isLessThan(Duration.ofMillis(1_000));
    }

    @Test
    @DisplayName("Ne garder que les changements d'état (comme la commande uniq)")
    void sansRepetitionsConsecutives() {
        Stream<EtatZone> etats = Stream.of(DORMANT, DORMANT, REVEIL, REVEIL, REVEIL, OUVERTURE, DANGER, DANGER, DORMANT);

        assertThat(etats.gather(sansRepetitions()).toList())
            .containsExactly(DORMANT, REVEIL, OUVERTURE, DANGER, DORMANT);
    }

    @Test
    @DisplayName("Répartir la hotte, dans l'ordre, en tournées de 5 kg maximum")
    void repartirEnTournees() {
        List<List<Cadeau>> tournees = HOTTE.stream().gather(tourneesDe(5_000)).toList();

        assertThat(tournees).extracting(List::size).containsExactly(4, 3, 1);
        assertThat(tournees)
            .extracting(tournee -> tournee.stream().mapToInt(Cadeau::poidsEnGrammes).sum())
            .containsExactly(4_000, 3_700, 3_300);
    }

    /**
     * Ne laisse passer un élément que s'il est différent de l'élément précédent.
     * 📝 L'état mémorise le dernier élément émis ; l'intégrateur reçoit (état, élément, aval) et ne pousse
     *    dans l'aval que si l'élément change. Il renvoie true pour continuer à recevoir des éléments.
     */
    static <T> Gatherer<T, ?, T> sansRepetitions() {
        final class Memoire {
            T dernier;
            boolean vide = true;
        }
        return Gatherer.ofSequential(
            Memoire::new,
            Gatherer.Integrator.ofGreedy((memoire, element, aval) -> {
                if (!memoire.vide && Objects.equals(memoire.dernier, element)) {
                    return true;
                }
                memoire.vide = false;
                memoire.dernier = element;
                return aval.push(element);
            })
        );
    }

    /**
     * Regroupe les cadeaux, dans l'ordre, en tournées dont le poids ne dépasse pas {@code poidsMaximal}.
     * 📝 L'état accumule la tournée en cours. Quand le prochain cadeau ferait dépasser le poids maximal,
     *    on pousse la tournée en cours dans l'aval et on en commence une nouvelle.
     *    Le finisseur pousse la dernière tournée, qui sinon serait perdue.
     */
    static Gatherer<Cadeau, ?, List<Cadeau>> tourneesDe(int poidsMaximal) {
        final class Tournee {
            List<Cadeau> cadeaux = new ArrayList<>();
            int poids = 0;
        }
        return Gatherer.ofSequential(
            Tournee::new,
            Gatherer.Integrator.ofGreedy((tournee, cadeau, aval) -> {
                if (!tournee.cadeaux.isEmpty() && tournee.poids + cadeau.poidsEnGrammes() > poidsMaximal) {
                    aval.push(List.copyOf(tournee.cadeaux));
                    tournee.cadeaux = new ArrayList<>();
                    tournee.poids = 0;
                }
                tournee.cadeaux.add(cadeau);
                tournee.poids += cadeau.poidsEnGrammes();
                return true;
            }),
            (tournee, aval) -> {
                if (!tournee.cadeaux.isEmpty()) {
                    aval.push(List.copyOf(tournee.cadeaux));
                }
            }
        );
    }

    private static String scanner(String zone) {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return zone + " : RAS";
    }
}

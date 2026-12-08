package school.coda.stream.m03_operations_terminales;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Cadeau;
import school.coda.stream.data.Enfant;
import school.coda.stream.data.Lutin;
import school.coda.stream.data.Releve;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static school.coda.stream.data.PoleNord.HOTTE;
import static school.coda.stream.data.PoleNord.LUTINS;
import static school.coda.stream.data.PoleNord.REGISTRE;
import static school.coda.stream.data.PoleNord.RELEVES;
import static school.coda.stream.data.Signaux.GQS;

/**
 * Module 3 — Les opérations terminales.
 * <p>
 * Une opération terminale déclenche le calcul et produit un résultat (ou un effet) : après elle, le flux est consommé.
 * <ul>
 *     <li>collecter : {@code toList()}, {@code collect(...)}</li>
 *     <li>compter / tester : {@code count}, {@code anyMatch}, {@code allMatch}, {@code noneMatch}</li>
 *     <li>chercher : {@code findFirst}, {@code findAny}, {@code min}, {@code max} → renvoient un {@link Optional}</li>
 *     <li>réduire : {@code reduce}, et sur les flux primitifs {@code sum}, {@code average}, {@code summaryStatistics}</li>
 * </ul>
 */
class OperationsTerminalesTest {

    @Test
    @DisplayName("Combien d'enfants vont recevoir du charbon ?")
    void combienDeCharbon() {
        long charbon = 0;

        assertThat(charbon).isEqualTo(4);
    }

    @Test
    @DisplayName("Un lutin a-t-il travaillé le 24 décembre ?")
    void unLutinATravailleLe24() {
        // 💡 anyMatch... dans un anyMatch
        boolean quelquUnATravaille = false;

        assertThat(quelquUnATravaille).isTrue();
    }

    @Test
    @DisplayName("Tous les lutins ont-ils produit ? Aucun enfant n'a-t-il une sagesse impossible ?")
    void allMatchEtNoneMatch() {
        boolean tousOntProduit = true;
        boolean aucuneSagesseImpossible = false;

        assertThat(tousOntProduit).isFalse();
        assertThat(aucuneSagesseImpossible).isTrue();
    }

    @Test
    @DisplayName("Le premier enfant d'Hawkins dans le registre")
    void premierEnfantDHawkins() {
        // 💡 findFirst renvoie un Optional : il peut ne rien y avoir
        Optional<Enfant> premier = Optional.empty();

        assertThat(premier).map(Enfant::prenom).contains("Will");
    }

    @Test
    @DisplayName("Le lutin le plus ancien et le plus jeune")
    void plusAncienEtPlusJeune() {
        // 💡 max / min avec un Comparator, puis orElseThrow
        Lutin plusAncien = null;
        Lutin plusJeune = null;

        assertThat(plusAncien.nom()).isEqualTo("Houx");
        assertThat(plusJeune.nom()).isEqualTo("Pixel");
    }

    @Test
    @DisplayName("Le poids total de la hotte")
    void poidsTotalDeLaHotte() {
        // 💡 mapToInt puis sum
        int poidsTotal = 0;

        assertThat(poidsTotal).isEqualTo(11_000);
    }

    @Test
    @DisplayName("La température moyenne du Labo dimensionnel")
    void temperatureMoyenne() {
        // 💡 average() renvoie un OptionalDouble (la moyenne d'un flux vide n'existe pas)
        double moyenne = 0;

        assertThat(moyenne).isCloseTo(5.83, within(0.01));
    }

    @Test
    @DisplayName("Les statistiques de sagesse du registre, en un seul passage")
    void statistiquesDeSagesse() {
        // 💡 summaryStatistics() calcule min, max, moyenne, somme et nombre d'un coup
        IntSummaryStatistics stats = new IntSummaryStatistics();

        assertThat(stats.getMin()).isEqualTo(12);
        assertThat(stats.getMax()).isEqualTo(100);
        assertThat(stats.getCount()).isEqualTo(15);
        assertThat(stats.getAverage()).isCloseTo(65.67, within(0.01));
    }

    @Test
    @DisplayName("Chapitre 6 : convertir un nombre GQS en décimal avec reduce")
    void convertirUnNombreGqs() {
        assertThat(gqsVersDecimal("❄")).isEqualTo(-1);
        assertThat(gqsVersDecimal("✦✦")).isEqualTo(12);
        assertThat(gqsVersDecimal("*☃")).isEqualTo(3);
        assertThat(gqsVersDecimal("✦*0❄")).isEqualTo(274);
    }

    @Test
    @DisplayName("reduce à 3 arguments : réduire des cadeaux en un poids")
    void reduceATroisArguments() {
        // 💡 reduce(identité, accumulateur, combineur) : quand le type du résultat (Integer)
        //    est différent du type des éléments (Cadeau). Le combineur sert à fusionner deux résultats partiels.
        int poids = 0;

        assertThat(poids).isEqualTo(11_000);
    }

    @Test
    @DisplayName("toList() renvoie une liste non modifiable")
    void toListEstNonModifiable() {
        // 💡 Stream.toList() (Java 16+) renvoie une liste immuable, contrairement à collect(Collectors.toList())
        List<String> jouets = new ArrayList<>();

        assertThatThrownBy(() -> jouets.add("Charbon")).isInstanceOf(UnsupportedOperationException.class);
    }

    static int gqsVersDecimal(String symboles) {
        // 💡 Chaque symbole vaut GQS.get(symbole) ; en base 5, on accumule : total * 5 + chiffre
        throw new UnsupportedOperationException("À implémenter");
    }
}

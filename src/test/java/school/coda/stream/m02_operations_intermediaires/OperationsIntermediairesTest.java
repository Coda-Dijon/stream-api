package school.coda.stream.m02_operations_intermediaires;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Enfant;
import school.coda.stream.data.Lutin;
import school.coda.stream.data.Production;
import school.coda.stream.data.Releve;

import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static school.coda.stream.data.PoleNord.LUTINS;
import static school.coda.stream.data.PoleNord.REGISTRE;
import static school.coda.stream.data.PoleNord.RELEVES;
import static school.coda.stream.data.PoleNord.lutinNomme;

/**
 * Module 2 — Les opérations intermédiaires.
 * <p>
 * Une opération intermédiaire renvoie un nouveau {@code Stream} : on les enchaîne pour décrire le calcul.
 * <ul>
 *     <li><strong>sans état</strong> : {@code filter}, {@code map}, {@code mapToInt}, {@code peek}...
 *     traitent chaque élément indépendamment</li>
 *     <li><strong>avec état</strong> : {@code distinct}, {@code sorted} doivent connaître les autres éléments</li>
 *     <li><strong>court-circuit</strong> : {@code limit}, {@code takeWhile} peuvent arrêter le flux avant la fin</li>
 * </ul>
 * Dans ce module, termine chaque flux par {@code .toList()}.
 */
class OperationsIntermediairesTest {

    @Test
    @DisplayName("Les prénoms de tous les enfants sages, dans l'ordre du registre")
    void prenomsDesEnfantsSages() {
        // 💡 filter puis map
        List<String> prenoms = List.of();

        assertThat(prenoms).containsExactly(
            "Lucas", "Noah", "Léa", "Chloé", "Inès", "Jules", "Adam", "Mila", "Will", "Max", "Dustin"
        );
    }

    @Test
    @DisplayName("Les noms complets des enfants de Dijon")
    void enfantsDeDijon() {
        List<String> dijonnais = List.of();

        assertThat(dijonnais).containsExactly("Lucas Martin", "Hugo Moreau", "Adam Fournier");
    }

    @Test
    @DisplayName("Les villes que le traîneau devra survoler (sans doublon)")
    void villesSansDoublon() {
        // 💡 distinct conserve l'ordre de première apparition
        List<String> villes = List.of();

        assertThat(villes).containsExactly(
            "Dijon", "Lyon", "Bruxelles", "Genève", "Montréal", "Paris", "Liège", "Québec", "Lausanne", "Hawkins"
        );
    }

    @Test
    @DisplayName("Les noms des lutins par ordre alphabétique")
    void lutinsParOrdreAlphabetique() {
        // 💡 sorted() utilise l'ordre naturel (Comparable)
        List<String> noms = List.of();

        assertThat(noms).containsExactly(
            "Biscuit", "Brum", "Cannelle", "Flocon", "Givre", "Grelot",
            "Houx", "Luma", "Myrtille", "Pixel", "Sorbet", "Tiko"
        );
    }

    @Test
    @DisplayName("Les 3 lutins les plus anciens de l'atelier")
    void lesTroisLutinsLesPlusAnciens() {
        // 💡 sorted(Comparator.comparingInt(...).reversed()) puis limit
        List<String> anciens = List.of();

        assertThat(anciens).containsExactly("Houx", "Brum", "Grelot");
    }

    @Test
    @DisplayName("Trier le registre par pays, puis par sagesse décroissante")
    void trierParPaysPuisSagesse() {
        // 💡 Comparator.comparing(...).thenComparing(..., Comparator.reverseOrder())
        //    Attention : .reversed() en bout de chaîne inverserait TOUT le tri, pas seulement le dernier critère.
        List<String> prenoms = List.of();

        assertThat(prenoms).containsExactly(
            "Noah", "Jules",                                    // Belgique
            "Chloé", "Zoé",                                     // Canada
            "Inès", "Lucas", "Adam", "Emma", "Gabriel", "Hugo", // France
            "Mila", "Léa",                                      // Suisse
            "Will", "Dustin", "Max"                             // États-Unis (le É est après le S !)
        );
    }

    @Test
    @DisplayName("Paginer le registre : la page 2, avec 5 enfants par page")
    void paginerLeRegistre() {
        int page = 2;
        int taille = 5;

        // 💡 skip puis limit
        List<String> prenoms = List.of();

        assertThat(prenoms).containsExactly("Chloé", "Gabriel", "Inès", "Jules", "Zoé");
    }

    @Test
    @DisplayName("Les jouets produits par Cannelle, en majuscules")
    void jouetsDeCannelle() {
        var cannelle = lutinNomme("Cannelle");

        List<String> jouets = List.of();

        assertThat(jouets).containsExactly("OURS POLAIRE", "JEU DE L'OIE", "PUZZLE PÔLE NORD");
    }

    @Test
    @DisplayName("Étable des rennes : les températures avant et après la chute")
    void avantEtApresLaChute() {
        var etable = RELEVES.stream()
            .filter(releve -> releve.zone().equals("Étable des rennes"))
            .map(Releve::temperature)
            .toList();

        // 💡 takeWhile garde les éléments TANT QUE la condition est vraie, dropWhile fait l'inverse.
        //    À la différence de filter, ils s'arrêtent au premier élément qui ne respecte pas la condition.
        List<Integer> avant = List.of();
        List<Integer> apres = List.of();

        assertThat(avant).containsExactly(6, 6, 6, 6);
        assertThat(apres).containsExactly(0, -6);
    }
}

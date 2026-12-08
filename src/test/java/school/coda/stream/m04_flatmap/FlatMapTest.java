package school.coda.stream.m04_flatmap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Atelier;
import school.coda.stream.data.Enfant;
import school.coda.stream.data.Production;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static school.coda.stream.data.PoleNord.LUTINS;
import static school.coda.stream.data.PoleNord.REGISTRE;

/**
 * Module 4 — Aplatir : flatMap et mapMulti.
 * <p>
 * {@code map} transforme 1 élément en 1 élément. {@code flatMap} transforme 1 élément en un flux de 0, 1 ou n
 * éléments, puis « aplatit » tous ces flux en un seul. C'est l'outil pour parcourir une collection de collections
 * (les souhaits de chaque enfant, les productions de chaque lutin...).
 * <p>
 * {@code mapMulti} (Java 16) fait la même chose de façon impérative : on « pousse » les éléments à émettre
 * dans un {@link Consumer}, sans créer de flux intermédiaire.
 */
class FlatMapTest {

    @Test
    @DisplayName("Combien de souhaits contient le registre au total ?")
    void nombreTotalDeSouhaits() {
        long souhaits = REGISTRE.stream().flatMap(enfant -> enfant.souhaits().stream()).count();

        assertThat(souhaits).isEqualTo(24);
    }

    @Test
    @DisplayName("La liste de fabrication : tous les souhaits différents, triés")
    void souhaitsDistinctsTries() {
        List<String> aFabriquer = REGISTRE.stream()
            .map(Enfant::souhaits)
            .flatMap(List::stream)
            .distinct()
            .sorted()
            .toList();

        assertThat(aFabriquer).containsExactly(
            "Détecteur de portail", "Guirlande alphabet", "Jeu de l'oie", "Livre des contes",
            "Ours polaire", "Poupée de neige", "Puzzle Pôle Nord", "Rennes en bois",
            "Robot Wall-U", "Talkie-walkie", "Traîneau miniature"
        );
    }

    @Test
    @DisplayName("La quantité totale de jouets produits par tous les lutins, sans boxing")
    void quantiteTotaleProduite() {
        // 📝 flatMapToInt évite de passer par des Integer (boxing).
        int quantite = LUTINS.stream()
            .flatMapToInt(lutin -> lutin.productions().stream().mapToInt(Production::quantite))
            .sum();

        assertThat(quantite).isEqualTo(242);
    }

    @Test
    @DisplayName("Le journal de l'atelier JOUETS : les jouets produits, par date")
    void journalDeLAtelierJouets() {
        List<String> journal = LUTINS.stream()
            .filter(lutin -> lutin.atelier() == Atelier.JOUETS)
            .flatMap(lutin -> lutin.productions().stream())
            .sorted(Comparator.comparing(Production::date))
            .map(Production::jouet)
            .toList();

        assertThat(journal).containsExactly(
            "Robot Wall-U", "Puzzle Pôle Nord", "Ours polaire", "Ours polaire",
            "Jeu de l'oie", "Puzzle Pôle Nord", "Robot Wall-U"
        );
    }

    @Test
    @DisplayName("Une étiquette « prénom → souhait » par souhait d'enfant sage, sans créer un flux par enfant")
    void etiquettesAvecMapMulti() {
        // 📝 mapMulti pousse 0..n éléments dans un Consumer, sans créer un Stream par enfant comme flatMap.
        List<String> etiquettes = REGISTRE.stream()
            .<String>mapMulti((enfant, emettre) -> {
                if (enfant.estSage()) {
                    enfant.souhaits().forEach(souhait -> emettre.accept(enfant.prenom() + " → " + souhait));
                }
            })
            .toList();

        assertThat(etiquettes)
            .hasSize(20)
            .contains("Will → Guirlande alphabet", "Noah → Livre des contes")
            .doesNotContain("Hugo → Détecteur de portail");
    }

    @Test
    @DisplayName("Retrouver les enfants du registre... et ignorer les intrus, sans isPresent ni get")
    void optionalStream() {
        List<String> recherches = List.of("Will Byers", "Eleven", "Dustin Henderson", "Démogorgon");

        List<String> trouves = recherches.stream()
            .map(FlatMapTest::chercherEnfant)
            .flatMap(Optional::stream)
            .map(Enfant::prenom)
            .toList();

        assertThat(trouves).containsExactly("Will", "Dustin");
    }

    private static Optional<Enfant> chercherEnfant(String nomComplet) {
        return REGISTRE.stream()
            .filter(enfant -> enfant.nomComplet().equals(nomComplet))
            .findFirst();
    }
}

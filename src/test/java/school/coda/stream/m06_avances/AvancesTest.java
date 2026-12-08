package school.coda.stream.m06_avances;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Cadeau;
import school.coda.stream.data.Enfant;
import school.coda.stream.data.Lutin;
import school.coda.stream.data.Releve;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collector;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static school.coda.stream.data.PoleNord.HOTTE;
import static school.coda.stream.data.PoleNord.LUTINS;
import static school.coda.stream.data.PoleNord.REGISTRE;
import static school.coda.stream.data.PoleNord.RELEVES;

/**
 * Module 6 — Pour aller plus loin.
 * <p>
 * Flux primitifs et indices, collector personnalisé, ordre d'évaluation, flux parallèles et leurs pièges,
 * collections séquencées (Java 21).
 */
class AvancesTest {

    @Test
    @DisplayName("Le podium des enfants les plus sages")
    void podiumDesEnfantsLesPlusSages() {
        List<Enfant> classement = REGISTRE.stream()
            .sorted(Comparator.comparingInt(Enfant::sagesse).reversed())
            .limit(3)
            .toList();

        // 📝 Les streams n'ont pas d'index : IntStream.range en fournit un.
        List<String> podium = IntStream.range(0, classement.size())
            .mapToObj(rang -> (rang + 1) + ". " + classement.get(rang).prenom())
            .toList();

        assertThat(podium).containsExactly("1. Will", "2. Inès", "3. Noah");
    }

    @Test
    @DisplayName("Les écarts de température successifs au Lac gelé")
    void ecartsDeTemperature() {
        int[] temperatures = RELEVES.stream()
            .filter(releve -> releve.zone().equals("Lac gelé"))
            .mapToInt(Releve::temperature)
            .toArray();

        int[] ecarts = IntStream.range(1, temperatures.length)
            .map(i -> temperatures[i] - temperatures[i - 1])
            .toArray();

        assertThat(ecarts).containsExactly(10, 5, 4, -4, -6);
    }

    @Test
    @DisplayName("Remplir le sac du Père Noël (5 kg maximum) avec ton propre Collector")
    void collectorPersonnalise() {
        Collector<Cadeau, Sac, Sac> versLeSac = Collector.of(() -> new Sac(5_000), Sac::ajouter, Sac::fusionner);
        Sac sac = HOTTE.stream().collect(versLeSac);

        assertThat(sac.poids()).isEqualTo(4_500);
        assertThat(sac.destinataires()).containsExactly(
            "Lucas Martin", "Noah Dubois", "Léa Petit", "Chloé Laurent", "Will Byers"
        );
    }

    @Test
    @DisplayName("Prédis : combien de lutins sont examinés ?")
    void ordreDEvaluation() {
        AtomicInteger examinesSansTri = new AtomicInteger();
        LUTINS.stream()
            .peek(lutin -> examinesSansTri.incrementAndGet())
            .filter(lutin -> lutin.anciennete() > 10)
            .findFirst();

        AtomicInteger examinesAvecTri = new AtomicInteger();
        LUTINS.stream()
            .peek(lutin -> examinesAvecTri.incrementAndGet())
            .sorted(Comparator.comparing(Lutin::nom))
            .filter(lutin -> lutin.anciennete() > 10)
            .findFirst();

        // ❓ Remplace -1 par tes prédictions.
        // 📝 Un flux traite les éléments un par un, de bout en bout (évaluation « verticale »)...
        //    sauf quand une opération avec état (sorted) doit tout voir avant de continuer.
        int predictionSansTri = 1;
        int predictionAvecTri = 12;

        assertThat(examinesSansTri).hasValue(predictionSansTri);
        assertThat(examinesAvecTri).hasValue(predictionAvecTri);
    }

    @Test
    @DisplayName("Le poids de la hotte + 100 g de papier cadeau")
    void reduceParalleleAvecUneMauvaiseIdentite() {
        // 🐞 Ce code donne un mauvais résultat (pas toujours le même). Trouve pourquoi, puis corrige-le.
        // 📝 En parallèle, l'identité de reduce est utilisée pour CHAQUE morceau du flux :
        //    elle doit être neutre (0 pour une somme).
        int poids = HOTTE.parallelStream()
            .map(Cadeau::poidsEnGrammes)
            .reduce(0, Integer::sum) + 100;

        assertThat(poids).isEqualTo(11_100);
    }

    @Test
    @DisplayName("Enregistrer les 10 000 premiers sons de clochettes")
    void effetsDeBordEnParallele() {
        // 🐞 Des sons se perdent (ou ça plante). Trouve pourquoi, puis corrige-le.
        // 📝 ArrayList n'est pas thread-safe. Ne modifie jamais d'état partagé depuis un flux :
        //    laisse le flux construire le résultat.
        List<Integer> sons = IntStream.rangeClosed(1, 10_000).parallel().boxed().toList();

        assertThat(sons).hasSize(10_000);
        assertThat(sons).startsWith(1, 2, 3).endsWith(10_000);
    }

    @Test
    @DisplayName("Décharger le traîneau en commençant par le dernier cadeau chargé, sans copier ni trier la hotte")
    void dechargerLeTraineau() {
        // 📝 List.reversed() (Java 21) renvoie une vue inversée, sans copie.
        List<String> premiersDecharges = HOTTE.reversed().stream()
            .limit(3)
            .map(Cadeau::destinataire)
            .toList();

        assertThat(premiersDecharges).containsExactly("Dustin Henderson", "Mila Girard", "Will Byers");
    }

    /**
     * Le sac du Père Noël : il accepte un cadeau tant que le poids maximal n'est pas dépassé,
     * sinon le cadeau reste au Pôle Nord pour la tournée suivante.
     */
    static final class Sac {
        private final int poidsMaximal;
        private final List<Cadeau> cadeaux = new ArrayList<>();

        Sac(int poidsMaximal) {
            this.poidsMaximal = poidsMaximal;
        }

        void ajouter(Cadeau cadeau) {
            if (poids() + cadeau.poidsEnGrammes() <= poidsMaximal) {
                cadeaux.add(cadeau);
            }
        }

        Sac fusionner(Sac autre) {
            autre.cadeaux.forEach(this::ajouter);
            return this;
        }

        int poids() {
            return cadeaux.stream().mapToInt(Cadeau::poidsEnGrammes).sum();
        }

        List<String> destinataires() {
            return Collections.unmodifiableList(cadeaux.stream().map(Cadeau::destinataire).toList());
        }
    }
}

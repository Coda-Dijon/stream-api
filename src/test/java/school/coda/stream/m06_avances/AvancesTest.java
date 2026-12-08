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
    @DisplayName("Indices : le podium des enfants les plus sages")
    void podiumDesEnfantsLesPlusSages() {
        List<Enfant> classement = REGISTRE.stream()
            .sorted(Comparator.comparingInt(Enfant::sagesse).reversed())
            .limit(3)
            .toList();

        // 💡 Les streams n'ont pas d'index : IntStream.range(0, taille) en fournit un
        List<String> podium = List.of();

        assertThat(podium).containsExactly("1. Will", "2. Inès", "3. Noah");
    }

    @Test
    @DisplayName("Indices : les écarts de température successifs au Lac gelé")
    void ecartsDeTemperature() {
        int[] temperatures = RELEVES.stream()
            .filter(releve -> releve.zone().equals("Lac gelé"))
            .mapToInt(Releve::temperature)
            .toArray();

        int[] ecarts = {};

        assertThat(ecarts).containsExactly(10, 5, 4, -4, -6);
    }

    @Test
    @DisplayName("Collector.of : remplir le sac du Père Noël (5 kg maximum)")
    void collectorPersonnalise() {
        // 💡 Collector.of(fournisseur, accumulateur, combineur) : la classe Sac fournit tout le nécessaire
        Sac sac = new Sac(5_000);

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

        // ❓ Un flux traite les éléments un par un, de bout en bout (évaluation « verticale »)...
        //    sauf quand une opération avec état doit tout voir avant de continuer.
        int predictionSansTri = -1;
        int predictionAvecTri = -1;

        assertThat(examinesSansTri).hasValue(predictionSansTri);
        assertThat(examinesAvecTri).hasValue(predictionAvecTri);
    }

    @Test
    @DisplayName("Parallèle : le poids de la hotte + 100 g de papier cadeau")
    void reduceParalleleAvecUneMauvaiseIdentite() {
        // 🐞 Ce code est faux : en parallèle, l'identité de reduce est utilisée pour CHAQUE morceau du flux.
        //    L'identité doit être neutre (0 pour une somme). Corrige-le.
        int poids = HOTTE.parallelStream()
            .map(Cadeau::poidsEnGrammes)
            .reduce(100, Integer::sum);

        assertThat(poids).isEqualTo(11_100);
    }

    @Test
    @DisplayName("Parallèle : enregistrer les 10 000 premiers sons de clochettes")
    void effetsDeBordEnParallele() {
        // 🐞 Ce code est faux : ArrayList n'est pas thread-safe, des sons se perdent (ou ça plante).
        //    Ne modifie pas d'état partagé depuis un flux : laisse le flux construire le résultat.
        List<Integer> sons = new ArrayList<>();
        IntStream.rangeClosed(1, 10_000).parallel().forEach(sons::add);

        assertThat(sons).hasSize(10_000);
        assertThat(sons).startsWith(1, 2, 3).endsWith(10_000);
    }

    @Test
    @DisplayName("Collections séquencées : décharger le traîneau en commençant par le dernier cadeau chargé")
    void dechargerLeTraineau() {
        // 💡 List.reversed() (Java 21) renvoie une vue inversée, sans copie
        List<String> premiersDecharges = List.of();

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

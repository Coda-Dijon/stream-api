package school.coda.stream.m09_vavr;

import io.vavr.Function1;
import io.vavr.Tuple2;
import io.vavr.collection.CharSeq;
import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import io.vavr.control.Option;
import io.vavr.control.Try;
import io.vavr.control.Validation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Enfant;
import school.coda.stream.data.Lutin;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static school.coda.stream.data.PoleNord.LUTINS;
import static school.coda.stream.data.PoleNord.REGISTRE;
import static school.coda.stream.data.Signaux.GQS;

/**
 * Module 9 (2/2) — Vavr : modéliser l'absence et l'échec, sans exception ni null.
 * <p>
 * Chapitre 18 : « Plus aucune exception ne doit traverser le système. Chaque échec doit être prévu, déclaré,
 * manipulable. » Vavr fournit des types qui rendent l'échec <strong>explicite dans la signature</strong> :
 * <ul>
 *     <li>{@link Option} : une valeur peut être absente</li>
 *     <li>{@link Try} : un calcul peut lever une exception, qu'on capture pour la manipuler comme une valeur</li>
 *     <li>{@link Either} : un résultat est soit un échec (gauche), soit un succès (droite) ; s'arrête à la première erreur</li>
 *     <li>{@link Validation} : comme Either, mais <strong>accumule</strong> toutes les erreurs</li>
 * </ul>
 * Tous se manipulent comme des flux : {@code map}, {@code flatMap}, {@code filter}, {@code getOrElse}, {@code fold}...
 */
class ControleVavrTest {

    // ---------------------------------------------------------------------------------------------------------------
    // Option
    // ---------------------------------------------------------------------------------------------------------------
    @Test
    @DisplayName("Le premier souhait d'un enfant du registre... s'il existe et s'il a des souhaits")
    void premierSouhaitOption() {
        assertThat(premierSouhait("Will Byers")).isEqualTo(Option.of("Talkie-walkie"));
        assertThat(premierSouhait("Gabriel Simon")).isEqualTo(Option.none());
        assertThat(premierSouhait("Eleven")).isEqualTo(Option.none());
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Try
    // ---------------------------------------------------------------------------------------------------------------
    @Test
    @DisplayName("Chapitre 6 : lire un nombre GQS, même quand l'Upside Down a corrompu un symbole")
    void lireUnNombreGqs() {
        assertThat(lireGqs("✦*0❄").get()).isEqualTo(274);

        Try<Integer> corrompu = lireGqs("✦?0");
        assertThat(corrompu.isFailure()).isTrue();
        assertThat(corrompu.getCause()).hasMessage("Symbole corrompu : ?");
    }

    @Test
    @DisplayName("La somme des relevés GQS lisibles, en ignorant les relevés corrompus")
    void sommeDesRelevesLisibles() {
        List<String> releves = List.of("✦*0❄", "✦?", "*☃", "☠");

        int somme = 0;

        assertThat(somme).isEqualTo(277);
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Either
    // ---------------------------------------------------------------------------------------------------------------
    @Test
    @DisplayName("Chapitre 18 : préparer le cadeau d'un enfant sans aucune exception")
    void preparerUnCadeau() {
        assertThat(preparer(enfant("Dustin", 77, "Détecteur de portail"))).isEqualTo(Either.right("Dustin ← Houx"));
        assertThat(preparer(enfant("Hugo", 12, "Détecteur de portail"))).isEqualTo(Either.left("Charbon pour Hugo"));
        assertThat(preparer(enfant("Robin", 80))).isEqualTo(Either.left("Aucun souhait pour Robin"));
        assertThat(preparer(enfant("Eleven", 95, "Gaufres"))).isEqualTo(Either.left("Personne ne fabrique Gaufres"));
    }

    @Test
    @DisplayName("Chapitre 18 : préparer tout le registre, en séparant les cadeaux prêts des problèmes")
    void preparerToutLeRegistre() {
        Tuple2<List<String>, List<String>> bilan = io.vavr.Tuple.of(List.empty(), List.empty());

        assertThat(bilan._1).hasSize(11).contains("Lucas ← Tiko", "Noah ← Cannelle", "Will ← Sorbet");
        assertThat(bilan._2).containsExactly(
            "Charbon pour Emma", "Charbon pour Hugo", "Charbon pour Gabriel", "Charbon pour Zoé"
        );
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Validation
    // ---------------------------------------------------------------------------------------------------------------
    @Test
    @DisplayName("Inscrire un enfant au registre en signalant TOUTES les erreurs d'un coup")
    void inscrireUnEnfant() {
        Validation<Seq<String>, Enfant> eleven = inscrire("Eleven", "Hopper", 95);
        assertThat(eleven.isValid()).isTrue();
        assertThat(eleven.get().nomComplet()).isEqualTo("Eleven Hopper");

        Validation<Seq<String>, Enfant> intrus = inscrire("", " ", 150);
        assertThat(intrus.isInvalid()).isTrue();
        assertThat(intrus.getError()).containsExactly(
            "Le prénom est obligatoire", "Le nom est obligatoire", "La sagesse doit être comprise entre 0 et 100"
        );
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Fonctions
    // ---------------------------------------------------------------------------------------------------------------
    @Test
    @DisplayName("Ne scanner chaque zone qu'une seule fois, même si on le demande plusieurs fois")
    void memoisation() {
        AtomicInteger scansReels = new AtomicInteger();
        Function1<String, String> scanner = zone -> {
            scansReels.incrementAndGet();
            return zone + " : RAS";
        };

        Function1<String, String> scannerEconome = scanner;

        List.of("Lac gelé", "Atelier Nord", "Lac gelé", "Lac gelé", "Atelier Nord").forEach(scannerEconome::apply);

        assertThat(scansReels).hasValue(2);
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Les fonctions à implémenter
    // ---------------------------------------------------------------------------------------------------------------

    /** Le premier souhait de l'enfant qui porte ce nom complet. */
    static Option<String> premierSouhait(String nomComplet) {
        throw new UnsupportedOperationException("À implémenter");
    }

    /** La valeur d'un nombre GQS, ou un échec dont le message est « Symbole corrompu : x ». */
    static Try<Integer> lireGqs(String symboles) {
        throw new UnsupportedOperationException("À implémenter");
    }

    /**
     * Identifie le cadeau de l'enfant (son premier souhait), puis trouve le premier lutin qui le fabrique.
     * Succès : « prénom ← lutin ». Échecs, dans cet ordre : « Charbon pour prénom » (enfant pas sage),
     * « Aucun souhait pour prénom », « Personne ne fabrique jouet ».
     */
    static Either<String, String> preparer(Enfant enfant) {
        throw new UnsupportedOperationException("À implémenter");
    }

    /** Un enfant valide, ou toutes les règles qu'il ne respecte pas (prénom et nom non vides, sagesse entre 0 et 100). */
    static Validation<Seq<String>, Enfant> inscrire(String prenom, String nom, int sagesse) {
        throw new UnsupportedOperationException("À implémenter");
    }

    private static Enfant enfant(String prenom, int sagesse, String... souhaits) {
        return new Enfant(prenom, "Test", "Hawkins", "États-Unis", sagesse, java.util.List.of(souhaits));
    }
}

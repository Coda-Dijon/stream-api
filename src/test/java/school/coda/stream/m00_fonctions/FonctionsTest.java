package school.coda.stream.m00_fonctions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Enfant;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static school.coda.stream.data.PoleNord.enfantNomme;

/**
 * Module 0 — Les fonctions comme des valeurs.
 * <p>
 * Avant de manipuler des flux, il faut être à l'aise avec ce qu'on leur passe : des fonctions.
 * En Java, une lambda ou une référence de méthode est l'implémentation d'une interface fonctionnelle
 * ({@link Function}, {@link Predicate}, {@link java.util.function.Supplier}, {@link BiFunction}...).
 * Ces interfaces se composent entre elles : {@code andThen}, {@code compose}, {@code and}, {@code negate}...
 */
class FonctionsTest {

    private static final Function<Integer, Integer> ajouter1 = x -> x + 1;
    private static final Function<Integer, Integer> doubler = x -> x * 2;

    @Test
    @DisplayName("Composer deux fonctions : ajouter 1 puis doubler, ou l'inverse")
    void composerDesFonctions() {
        Function<Integer, Integer> ajouter1PuisDoubler = x -> x;
        Function<Integer, Integer> doublerPuisAjouter1 = x -> x;

        assertThat(ajouter1PuisDoubler.apply(5)).isEqualTo(12);
        assertThat(doublerPuisAjouter1.apply(5)).isEqualTo(11);
    }

    @Test
    @DisplayName("Chapitre 1 : décoder un octet du message sous la surface, en réutilisant les fonctions existantes")
    void decoderUnOctet() {
        Function<String, Integer> binaireVersEntier = octet -> Integer.parseInt(octet, 2);
        Function<Integer, Character> entierVersCaractere = code -> (char) code.intValue();

        Function<String, Character> decoder = octet -> '?';

        assertThat(decoder.apply("01001100")).isEqualTo('L');
        assertThat(decoder.apply("01010101")).isEqualTo('U');
        assertThat(decoder.apply("01010100")).isEqualTo('T');
    }

    @Test
    @DisplayName("Qui recevra un cadeau, qui recevra du charbon ?")
    void combinerDesPredicats() {
        Predicate<Enfant> estSage = Enfant::estSage;
        Predicate<Enfant> aDesSouhaits = enfant -> !enfant.souhaits().isEmpty();

        Predicate<Enfant> recevraUnCadeau = enfant -> false;
        Predicate<Enfant> recevraDuCharbon = enfant -> false;

        assertThat(recevraUnCadeau.test(enfantNomme("Lucas Martin"))).isTrue();
        assertThat(recevraUnCadeau.test(enfantNomme("Hugo Moreau"))).isFalse();
        assertThat(recevraDuCharbon.test(enfantNomme("Hugo Moreau"))).isTrue();
        assertThat(recevraDuCharbon.test(enfantNomme("Will Byers"))).isFalse();
    }

    @Test
    @DisplayName("Le rire du Père Noël, sans écrire la moindre lambda")
    void referencesDeMethode() {
        BiFunction<String, Integer, String> repeter = (texte, fois) -> "";
        Function<Enfant, String> nomComplet = enfant -> "";

        assertThat(repeter.apply("Ho ", 3)).isEqualTo("Ho Ho Ho ");
        assertThat(nomComplet.apply(enfantNomme("Dustin Henderson"))).isEqualTo("Dustin Henderson");
    }

    @Test
    @DisplayName("Un signal de l'Upside Down est-il symétrique ?")
    void signalSymetrique() {
        assertThat(estSymetrique("~*~")).isTrue();
        assertThat(estSymetrique("*~~*")).isTrue();
        assertThat(estSymetrique("*~")).isFalse();
    }

    @Test
    @DisplayName("Des nombres dont l'écriture binaire est symétrique, en réutilisant les fonctions existantes")
    void binaireSymetrique() {
        Function<Integer, String> enBinaire = Integer::toBinaryString;
        Predicate<String> symetrique = FonctionsTest::estSymetrique;

        Function<Integer, Boolean> aUnBinaireSymetrique = nombre -> false;

        assertThat(aUnBinaireSymetrique.apply(9)).isTrue();     // 1001
        assertThat(aUnBinaireSymetrique.apply(585)).isTrue();   // 1001001001
        assertThat(aUnBinaireSymetrique.apply(2026)).isFalse(); // 11111101010
    }

    @Test
    @DisplayName("Un premier souhait... ou du charbon, sans if ni null")
    void optionalDeBase() {
        Function<Enfant, Optional<String>> premierSouhait = enfant -> enfant.souhaits().isEmpty()
            ? Optional.empty()
            : Optional.of(enfant.souhaits().getFirst());

        String pourLucas = null;
        String pourGabriel = null;

        assertThat(pourLucas).isEqualTo("ROBOT WALL-U");
        assertThat(pourGabriel).isEqualTo("CHARBON");
    }

    static boolean estSymetrique(String signal) {
        throw new UnsupportedOperationException("À implémenter");
    }
}

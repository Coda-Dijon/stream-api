package school.coda.stream.m01_creation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Module 1 — Créer des flux.
 * <p>
 * Un {@link Stream} n'est pas une collection : c'est une <em>recette</em> qui décrit un calcul sur une source.
 * La source peut être des valeurs, un tableau, une collection, une séquence de nombres, une suite infinie,
 * les caractères d'une chaîne ou les lignes d'un fichier.
 * <p>
 * Un flux est <strong>paresseux</strong> (rien ne s'exécute tant qu'aucune opération terminale n'est appelée)
 * et <strong>à usage unique</strong> (on ne peut le consommer qu'une seule fois).
 */
class CreationTest {

    @Test
    @DisplayName("À partir de valeurs : les rennes de garde ce soir")
    void depuisDesValeurs() {
        // 💡 Stream.of(...)
        Stream<String> rennes = Stream.empty();

        assertThat(rennes.toList()).containsExactly("Fulgur", "Comète", "Tornade", "Danseur");
    }

    @Test
    @DisplayName("À partir d'un tableau : les zones sous surveillance")
    void depuisUnTableau() {
        String[] zones = {"ZONE-A", "ZONE-B", "ZONE-C", "ZONE-D", "ZONE-E"};

        // 💡 Arrays.stream(...)
        Stream<String> flux = Stream.empty();

        assertThat(flux.count()).isEqualTo(5);
    }

    @Test
    @DisplayName("Chapitre 4 : numéroter les 12 clochettes du traîneau")
    void numeroterLesClochettes() {
        // 💡 IntStream.rangeClosed puis boxed() pour passer de int à Integer
        List<Integer> numeros = List.of();

        assertThat(numeros).hasSize(12).startsWith(1, 2, 3).endsWith(12);
    }

    @Test
    @DisplayName("Chapitre 6 : les 5 premières puissances du système GQS (base 5)")
    void puissancesDuGqs() {
        // 💡 Stream.iterate(graine, fonctionSuivante) produit une suite infinie : pense à limit
        List<Integer> puissances = List.of();

        assertThat(puissances).containsExactly(1, 5, 25, 125, 625);
    }

    @Test
    @DisplayName("Combien de jours de l'Avent reste-t-il, du 8 au 24 décembre inclus ?")
    void joursAvantNoel() {
        LocalDate aujourdhui = LocalDate.of(2026, 12, 8);
        LocalDate reveillon = LocalDate.of(2026, 12, 24);

        // 💡 Stream.iterate(graine, conditionDeContinuation, fonctionSuivante) : l'équivalent d'une boucle for
        long joursRestants = 0;

        assertThat(joursRestants).isEqualTo(17);
    }

    @Test
    @DisplayName("Faire tomber 5 flocons")
    void faireTomberDesFlocons() {
        // 💡 Stream.generate(Supplier) puis limit, et Collectors.joining() pour assembler les chaînes
        String neige = "";

        assertThat(neige).isEqualTo("❄❄❄❄❄");
    }

    @Test
    @DisplayName("Chapitre 16 : compter les flocons (*) d'un signal de l'Upside Down")
    void compterLesFlocons() {
        String signal = "~***/~*~*/*~*";

        // 💡 String.chars() renvoie un IntStream des caractères
        long flocons = 0;

        assertThat(flocons).isEqualTo(7);
    }

    @Test
    @DisplayName("Chapitre 16 : découper un signal en lettres")
    void decouperUnSignal() {
        String signal = "~***/~*~*/*~*";

        // 💡 Pattern.compile(...).splitAsStream(...)
        List<String> lettres = List.of();

        assertThat(lettres).containsExactly("~***", "~*~*", "*~*");
    }

    @Test
    @DisplayName("Chapitre 10 : lire le journal des détecteurs de portails")
    void lireLeJournalDesPortails() throws IOException, URISyntaxException {
        Path journal = Path.of(Objects.requireNonNull(getClass().getClassLoader().getResource("portails.log")).toURI());

        // 💡 Files.lines renvoie un Stream<String> qui garde le fichier ouvert : utilise un try-with-resources.
        //    Ignore les lignes vides et les commentaires (qui commencent par #).
        long observations = 0;

        assertThat(observations).isEqualTo(14);
    }

    @Test
    @DisplayName("Concaténer l'équipe de garde et un remplaçant... qui n'existe peut-être pas")
    void concatenerEtOfNullable() {
        String remplacant = null;

        // 💡 Stream.concat et Stream.ofNullable (un flux vide si la valeur est null)
        List<String> equipe = List.of();

        assertThat(equipe).containsExactly("Luma", "Brum");
    }

    @Test
    @DisplayName("Prédis : un flux est paresseux")
    void unFluxEstParesseux() {
        List<String> journal = new ArrayList<>();
        Stream<String> flux = Stream.of("Tiko", "Luma", "Brum")
            .peek(journal::add)
            .map(String::toUpperCase);

        // ❓ Combien d'éléments sont passés dans peek à ce stade ? Remplace -1 par ta prédiction.
        int predictionAvantOperationTerminale = -1;
        assertThat(journal).hasSize(predictionAvantOperationTerminale);

        flux.findFirst();

        // ❓ Et après findFirst ?
        int predictionApresFindFirst = -1;
        assertThat(journal).hasSize(predictionApresFindFirst);
    }
}

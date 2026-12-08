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
    @DisplayName("Les rennes de garde ce soir")
    void depuisDesValeurs() {
        Stream<String> rennes = Stream.of("Fulgur", "Comète", "Tornade", "Danseur");

        assertThat(rennes.toList()).containsExactly("Fulgur", "Comète", "Tornade", "Danseur");
    }

    @Test
    @DisplayName("Les zones sous surveillance")
    void depuisUnTableau() {
        String[] zones = {"ZONE-A", "ZONE-B", "ZONE-C", "ZONE-D", "ZONE-E"};

        Stream<String> flux = Arrays.stream(zones);

        assertThat(flux.count()).isEqualTo(5);
    }

    @Test
    @DisplayName("Chapitre 4 : numéroter les 12 clochettes du traîneau")
    void numeroterLesClochettes() {
        List<Integer> numeros = IntStream.rangeClosed(1, 12).boxed().toList();

        assertThat(numeros).hasSize(12).startsWith(1, 2, 3).endsWith(12);
    }

    @Test
    @DisplayName("Chapitre 6 : les 5 premières puissances du système GQS (base 5)")
    void puissancesDuGqs() {
        // 📝 Stream.iterate(graine, suivant) produit une suite infinie : sans limit, le test ne se termine jamais.
        List<Integer> puissances = Stream.iterate(1, puissance -> puissance * 5).limit(5).toList();

        assertThat(puissances).containsExactly(1, 5, 25, 125, 625);
    }

    @Test
    @DisplayName("Combien de jours de l'Avent reste-t-il, du 8 au 24 décembre inclus ? (en itérant sur les dates)")
    void joursAvantNoel() {
        LocalDate aujourdhui = LocalDate.of(2026, 12, 8);
        LocalDate reveillon = LocalDate.of(2026, 12, 24);

        // 📝 Stream.iterate(graine, condition, suivant) est l'équivalent d'une boucle for.
        long joursRestants = Stream.iterate(aujourdhui, jour -> !jour.isAfter(reveillon), jour -> jour.plusDays(1))
            .count();

        assertThat(joursRestants).isEqualTo(17);
    }

    @Test
    @DisplayName("Faire tomber 5 flocons")
    void faireTomberDesFlocons() {
        String neige = Stream.generate(() -> "❄").limit(5).collect(Collectors.joining());

        assertThat(neige).isEqualTo("❄❄❄❄❄");
    }

    @Test
    @DisplayName("Chapitre 16 : compter les flocons (*) d'un signal de l'Upside Down")
    void compterLesFlocons() {
        String signal = "~***/~*~*/*~*";

        long flocons = signal.chars().filter(caractere -> caractere == '*').count();

        assertThat(flocons).isEqualTo(7);
    }

    @Test
    @DisplayName("Chapitre 16 : découper un signal en lettres")
    void decouperUnSignal() {
        String signal = "~***/~*~*/*~*";

        List<String> lettres = Pattern.compile("/").splitAsStream(signal).toList();

        assertThat(lettres).containsExactly("~***", "~*~*", "*~*");
    }

    @Test
    @DisplayName("Chapitre 10 : lire le journal des détecteurs de portails")
    void lireLeJournalDesPortails() throws IOException, URISyntaxException {
        Path journal = Path.of(Objects.requireNonNull(getClass().getClassLoader().getResource("portails.log")).toURI());

        // Une observation n'est ni une ligne vide, ni un commentaire (#).
        // 📝 Files.lines garde le fichier ouvert tant que le flux n'est pas fermé : try-with-resources obligatoire.
        long observations;
        try (Stream<String> lignes = Files.lines(journal)) {
            observations = lignes
                .filter(ligne -> !ligne.isBlank())
                .filter(ligne -> !ligne.startsWith("#"))
                .count();
        }

        assertThat(observations).isEqualTo(14);
    }

    @Test
    @DisplayName("L'équipe de garde et son remplaçant... qui n'existe peut-être pas (sans if)")
    void concatenerEtOfNullable() {
        String remplacant = null;

        List<String> equipe = Stream.concat(Stream.of("Luma", "Brum"), Stream.ofNullable(remplacant)).toList();

        assertThat(equipe).containsExactly("Luma", "Brum");
    }

    @Test
    @DisplayName("Prédis : que s'est-il vraiment exécuté ?")
    void unFluxEstParesseux() {
        List<String> journal = new ArrayList<>();
        Stream<String> flux = Stream.of("Tiko", "Luma", "Brum")
            .peek(journal::add)
            .map(String::toUpperCase);

        // ❓ Combien d'éléments sont passés dans peek à ce stade ? Remplace -1 par ta prédiction.
        // 📝 Un flux est paresseux : sans opération terminale, rien ne s'exécute.
        int predictionAvantOperationTerminale = 0;
        assertThat(journal).hasSize(predictionAvantOperationTerminale);

        flux.findFirst();

        // ❓ Et après findFirst ?
        // 📝 findFirst court-circuite : il s'arrête dès le premier élément trouvé.
        int predictionApresFindFirst = 1;
        assertThat(journal).hasSize(predictionApresFindFirst);
    }
}

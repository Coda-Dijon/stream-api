package school.coda.stream.m09_vavr;

import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.collection.CharSeq;
import io.vavr.collection.List;
import io.vavr.collection.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.coda.stream.data.Atelier;
import school.coda.stream.data.Cadeau;
import school.coda.stream.data.Enfant;
import school.coda.stream.data.EtatZone;
import school.coda.stream.data.Lutin;
import school.coda.stream.data.Releve;

import static org.assertj.core.api.Assertions.assertThat;
import static school.coda.stream.data.EtatZone.DANGER;
import static school.coda.stream.data.EtatZone.OUVERTURE;
import static school.coda.stream.data.EtatZone.REVEIL;
import static school.coda.stream.data.EtatZone.STABLE;
import static school.coda.stream.data.PoleNord.HOTTE;
import static school.coda.stream.data.PoleNord.LUTINS;
import static school.coda.stream.data.PoleNord.REGISTRE;
import static school.coda.stream.data.PoleNord.RELEVES;
import static school.coda.stream.data.Signaux.GQS;

/**
 * Module 9 (1/2) — Vavr : des collections immuables et persistantes.
 * <p>
 * <a href="https://vavr.io">Vavr</a> est une bibliothèque fonctionnelle pour Java. Ses collections
 * ({@link List}, {@code Vector}, {@code HashMap}, {@link CharSeq}...) sont <strong>immuables</strong> :
 * chaque « modification » renvoie une nouvelle collection, qui partage sa structure avec l'ancienne (persistance).
 * Plus besoin de passer par {@code stream()} et {@code collect(...)} : les opérations sont directement sur la collection,
 * et elles sont plus nombreuses que dans la Stream API.
 * <p>
 * Attention aux imports : ici, {@code List} et {@code Map} sont celles de Vavr ({@code io.vavr.collection}).
 * Les données du Pôle Nord sont des collections Java : {@code List.ofAll(...)} fait le pont.
 */
class CollectionsVavrTest {

    @Test
    @DisplayName("Renforcer l'équipe de garde sans toucher à l'équipe d'origine")
    void collectionPersistante() {
        List<String> equipe = List.of("Tiko", "Luma");

        List<String> renforcee = equipe;

        assertThat(equipe).containsExactly("Tiko", "Luma");
        assertThat(renforcee).containsExactly("Tiko", "Luma", "Brum");
    }

    @Test
    @DisplayName("Le podium des enfants les plus sages, en une seule chaîne et sans IntStream")
    void podium() {
        List<String> podium = List.empty();

        assertThat(podium).containsExactly("1. Will", "2. Inès", "3. Noah");
    }

    @Test
    @DisplayName("Le nombre de lutins par atelier, sans Collectors")
    void lutinsParAtelier() {
        Map<Atelier, Integer> parAtelier = io.vavr.collection.HashMap.empty();

        assertThat(parAtelier.get(Atelier.JOUETS).getOrElse(0)).isEqualTo(3);
        assertThat(parAtelier.get(Atelier.ELFCLOUD).getOrElse(0)).isEqualTo(3);
        assertThat(parAtelier.get(Atelier.EMBALLAGE).getOrElse(0)).isEqualTo(2);
    }

    @Test
    @DisplayName("Le plus jeune et le plus ancien des lutins, réunis dans un tuple")
    void tuple() {
        Tuple2<String, String> extremes = Tuple.of("", "");

        assertThat(extremes._1).isEqualTo("Pixel");
        assertThat(extremes._2).isEqualTo("Houx");
    }

    @Test
    @DisplayName("Chapitre 9 : l'évolution du Lac gelé, sans Gatherer")
    void fenetresGlissantes() {
        List<Integer> lacGele = List.ofAll(RELEVES)
            .filter(releve -> releve.zone().equals("Lac gelé"))
            .map(Releve::temperature);

        List<EtatZone> evolution = List.empty();

        assertThat(evolution).containsExactly(OUVERTURE, REVEIL, STABLE, DANGER);
    }

    @Test
    @DisplayName("Chapitre 6 : convertir un nombre GQS, en parcourant directement la chaîne de symboles")
    void foldLeftGqs() {
        int valeur = 0;

        assertThat(valeur).isEqualTo(274);
    }

    @Test
    @DisplayName("Le poids du traîneau après chaque cadeau chargé")
    void poidsCumule() {
        List<Integer> poidsCumules = List.empty();

        assertThat(poidsCumules).containsExactly(1_500, 2_000, 2_800, 4_000, 6_000, 6_500, 7_700, 11_000);
    }

    @Test
    @DisplayName("Cadeau ou charbon ? Les deux listes de prénoms d'un coup")
    void partition() {
        Tuple2<List<String>, List<String>> verdict = Tuple.of(List.empty(), List.empty());

        assertThat(verdict._1).hasSize(11);
        assertThat(verdict._2).containsExactly("Emma", "Hugo", "Gabriel", "Zoé");
    }

    @Test
    @DisplayName("Retour au monde Java : la liste des destinataires pour une API qui attend une java.util.List")
    void interoperabilite() {
        java.util.List<String> destinataires = java.util.List.of();

        assertThat(destinataires).hasSize(8).startsWith("Lucas Martin");
    }
}

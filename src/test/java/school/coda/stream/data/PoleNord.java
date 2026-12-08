package school.coda.stream.data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

import static school.coda.stream.data.Atelier.*;
import static school.coda.stream.data.Categorie.*;

/**
 * Les données de l'atelier du Père Noël, telles que les lutins ont pu les sauver de l'Upside Down.
 * <p>
 * Ces données sont immuables : aucun exercice n'a besoin de les modifier.
 */
public final class PoleNord {

    private PoleNord() {
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Les lutins et leurs productions (chapitre 5 : « Un classement sous influence »)
    // ---------------------------------------------------------------------------------------------------------------
    public static final List<Lutin> LUTINS = List.of(
        new Lutin("Tiko", JOUETS, 12)
            .produit(production("Robot Wall-U", ROBOT, 10, 4, 1))
            .produit(production("Ours polaire", PELUCHE, 25, 5, 3)),
        new Lutin("Luma", JOUETS, 8)
            .produit(production("Puzzle Pôle Nord", PUZZLE, 15, 3, 2))
            .produit(production("Robot Wall-U", ROBOT, 5, 5, 24)),
        new Lutin("Brum", TRAINEAU, 30)
            .produit(production("Traîneau miniature", MAQUETTE, 8, 5, 5)),
        new Lutin("Givre", EMBALLAGE, 3)
            .produit(production("Poupée de neige", POUPEE, 20, 2, 4))
            .produit(production("Ours polaire", PELUCHE, 10, 3, 10)),
        new Lutin("Flocon", EMBALLAGE, 5)
            .produit(production("Livre des contes", LIVRE, 30, 4, 6)),
        new Lutin("Cannelle", JOUETS, 15)
            .produit(production("Ours polaire", PELUCHE, 18, 4, 7))
            .produit(production("Jeu de l'oie", JEU_DE_SOCIETE, 12, 5, 11))
            .produit(production("Puzzle Pôle Nord", PUZZLE, 6, 4, 20)),
        new Lutin("Houx", LABO_DIMENSIONNEL, 42)
            .produit(production("Détecteur de portail", ROBOT, 3, 5, 8)),
        new Lutin("Myrtille", ELFCLOUD, 7)
            .produit(production("Jeu de l'oie", JEU_DE_SOCIETE, 9, 3, 9)),
        new Lutin("Grelot", TRAINEAU, 20)
            .produit(production("Traîneau miniature", MAQUETTE, 12, 4, 12))
            .produit(production("Rennes en bois", MAQUETTE, 16, 3, 15)),
        new Lutin("Biscuit", ELFCLOUD, 2)
            .produit(production("Livre des contes", LIVRE, 7, 2, 14)),
        new Lutin("Sorbet", LABO_DIMENSIONNEL, 11)
            .produit(production("Talkie-walkie", ROBOT, 14, 4, 16))
            .produit(production("Guirlande alphabet", MAQUETTE, 22, 5, 18)),
        new Lutin("Pixel", ELFCLOUD, 1)
    );

    // ---------------------------------------------------------------------------------------------------------------
    // Le registre des enfants (chapitre 2 : « Le registre corrompu »)
    // ---------------------------------------------------------------------------------------------------------------
    public static final List<Enfant> REGISTRE = List.of(
        new Enfant("Lucas", "Martin", "Dijon", "France", 82, List.of("Robot Wall-U", "Talkie-walkie")),
        new Enfant("Emma", "Bernard", "Lyon", "France", 45, List.of("Ours polaire")),
        new Enfant("Noah", "Dubois", "Bruxelles", "Belgique", 91, List.of("Jeu de l'oie", "Livre des contes", "Talkie-walkie")),
        new Enfant("Léa", "Petit", "Genève", "Suisse", 67, List.of("Puzzle Pôle Nord")),
        new Enfant("Hugo", "Moreau", "Dijon", "France", 12, List.of("Détecteur de portail")),
        new Enfant("Chloé", "Laurent", "Montréal", "Canada", 58, List.of("Poupée de neige", "Ours polaire")),
        new Enfant("Gabriel", "Simon", "Paris", "France", 30, List.of()),
        new Enfant("Inès", "Michel", "Lyon", "France", 99, List.of("Guirlande alphabet", "Livre des contes")),
        new Enfant("Jules", "Garcia", "Liège", "Belgique", 50, List.of("Robot Wall-U")),
        new Enfant("Zoé", "Roux", "Québec", "Canada", 49, List.of("Traîneau miniature", "Rennes en bois")),
        new Enfant("Adam", "Fournier", "Dijon", "France", 73, List.of("Talkie-walkie", "Jeu de l'oie")),
        new Enfant("Mila", "Girard", "Lausanne", "Suisse", 88, List.of("Ours polaire", "Puzzle Pôle Nord")),
        new Enfant("Will", "Byers", "Hawkins", "États-Unis", 100, List.of("Talkie-walkie", "Guirlande alphabet")),
        new Enfant("Max", "Mayfield", "Hawkins", "États-Unis", 64, List.of("Rennes en bois")),
        new Enfant("Dustin", "Henderson", "Hawkins", "États-Unis", 77, List.of("Détecteur de portail", "Talkie-walkie"))
    );

    // ---------------------------------------------------------------------------------------------------------------
    // La hotte : les cadeaux prêts à être chargés dans le traîneau
    // ---------------------------------------------------------------------------------------------------------------
    public static final List<Cadeau> HOTTE = List.of(
        new Cadeau("Robot Wall-U", "Lucas Martin", 1500),
        new Cadeau("Talkie-walkie", "Noah Dubois", 500),
        new Cadeau("Puzzle Pôle Nord", "Léa Petit", 800),
        new Cadeau("Ours polaire", "Chloé Laurent", 1200),
        new Cadeau("Guirlande alphabet", "Inès Michel", 2000),
        new Cadeau("Talkie-walkie", "Will Byers", 500),
        new Cadeau("Ours polaire", "Mila Girard", 1200),
        new Cadeau("Détecteur de portail", "Dustin Henderson", 3300)
    );

    // ---------------------------------------------------------------------------------------------------------------
    // Les capteurs thermiques (chapitres 8 et 9 : « Les températures fracturées », « Le détecteur de portails »)
    // Un relevé par zone et par heure, à partir du 8 décembre 2026 à minuit, triés par instant.
    // ---------------------------------------------------------------------------------------------------------------
    public static final List<String> ZONES = List.of(
        "Atelier Nord", "Étable des rennes", "Forêt de sapins", "Lac gelé", "Labo dimensionnel"
    );

    private static final int[][] TEMPERATURES_PAR_ZONE = {
        {-12, -12, -12, -12, -8, -4},  // Atelier Nord
        {6, 6, 6, 6, 0, -6},           // Étable des rennes
        {-4, 0, 6, 4, 2, 0},           // Forêt de sapins
        {-10, 0, 5, 9, 5, -1},         // Lac gelé
        {8, 2, 10, 10, 5, 0}           // Labo dimensionnel
    };

    private static final LocalDateTime DEBUT_DES_RELEVES = LocalDateTime.of(2026, 12, 8, 0, 0);

    public static final List<Releve> RELEVES = IntStream.range(0, TEMPERATURES_PAR_ZONE[0].length)
        .boxed()
        .flatMap(heure -> IntStream.range(0, ZONES.size())
            .mapToObj(zone -> new Releve(
                ZONES.get(zone),
                DEBUT_DES_RELEVES.plusHours(heure),
                TEMPERATURES_PAR_ZONE[zone][heure])))
        .toList();

    // ---------------------------------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------------------------------
    public static Lutin lutinNomme(String nom) {
        return LUTINS.stream()
            .filter(lutin -> lutin.nom().equals(nom))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("Aucun lutin ne s'appelle " + nom));
    }

    public static Enfant enfantNomme(String nomComplet) {
        return REGISTRE.stream()
            .filter(enfant -> enfant.nomComplet().equals(nomComplet))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("Aucun enfant ne s'appelle " + nomComplet));
    }

    private static Production production(String jouet, Categorie categorie, int quantite, int qualite, int jourDeDecembre) {
        return new Production(jouet, categorie, quantite, qualite, LocalDate.of(2026, 12, jourDeDecembre));
    }
}

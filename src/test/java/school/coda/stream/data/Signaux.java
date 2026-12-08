package school.coda.stream.data;

import java.util.Map;

/** Les systèmes de codage rencontrés pendant l'aventure. */
public final class Signaux {

    private Signaux() {
    }

    /**
     * Morse de l'Upside Down (chapitre 16) : `*` (flocon) remplace le point, `~` (grelot) le tiret,
     * `/` sépare les lettres et `//` sépare les mots.
     */
    public static final Map<Character, String> MORSE_UPSIDE_DOWN = Map.ofEntries(
        Map.entry('A', "*~"), Map.entry('B', "~***"), Map.entry('C', "~*~*"), Map.entry('D', "~**"),
        Map.entry('E', "*"), Map.entry('F', "**~*"), Map.entry('G', "~~*"), Map.entry('H', "****"),
        Map.entry('I', "**"), Map.entry('J', "*~~~"), Map.entry('K', "~*~"), Map.entry('L', "*~**"),
        Map.entry('M', "~~"), Map.entry('N', "~*"), Map.entry('O', "~~~"), Map.entry('P', "*~~*"),
        Map.entry('Q', "~~*~"), Map.entry('R', "*~*"), Map.entry('S', "***"), Map.entry('T', "~"),
        Map.entry('U', "**~"), Map.entry('V', "***~"), Map.entry('W', "*~~"), Map.entry('X', "~**~"),
        Map.entry('Y', "~*~~"), Map.entry('Z', "~~**")
    );

    /**
     * Glacial Quantifier Symbols (chapitre 6) : système en base 5 dont les chiffres vont de -2 à +2.
     * Exemple : {@code ✦*0❄ = 2×125 + 1×25 + 0×5 + (-1)×1 = 274}.
     */
    public static final Map<Character, Integer> GQS = Map.of(
        '☃', -2,
        '❄', -1,
        '0', 0,
        '*', 1,
        '✦', 2
    );
}

package school.coda.stream.data;

import java.time.LocalDateTime;

/** Une mesure de température envoyée par un capteur thermique de l'atelier. */
public record Releve(String zone, LocalDateTime instant, int temperature) {
}

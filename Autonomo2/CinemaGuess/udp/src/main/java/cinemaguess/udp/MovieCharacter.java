
package cinemaguess.udp;

import java.util.List;
import java.util.Locale;
import java.text.Normalizer;

public class MovieCharacter {

    private final String name;
    private final String movie;
    private final String image;
    private final List<String> clues;
    private final List<String> aliases;

    public MovieCharacter(
            String name,
            String movie,
            String image,
            List<String> clues,
            List<String> aliases) {

        this.name = name;
        this.movie = movie;
        this.image = image;
        this.clues = List.copyOf(clues);
        this.aliases = List.copyOf(aliases);
    }

    public String getName() {
        return name;
    }

    public String getMovie() {
        return movie;
    }

    public String getImage() {
        return image;
    }

    public List<String> getClues() {
        return clues;
    }

    public boolean matches(String answer) {

        String normalized = normalize(answer);

        if (normalize(name).equals(normalized)) {
            return true;
        }

        for (String alias : aliases) {
            if (normalize(alias).equals(normalized)) {
                return true;
            }
        }

        return false;
    }

    private String normalize(String text) {

        return Normalizer.normalize(
                text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("\\s+", " ");
    }
}

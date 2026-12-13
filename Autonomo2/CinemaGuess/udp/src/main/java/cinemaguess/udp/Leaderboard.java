
package cinemaguess.udp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class Leaderboard {

    private static final Path FILE =
            Path.of("data", "leaderboard.json");

    private final List<JSONObject> entries =
            new ArrayList<>();

    public Leaderboard() throws IOException {

        load();
    }

    private void load() throws IOException {

        entries.clear();

        if (!Files.exists(FILE)) {

            Files.createDirectories(FILE.getParent());

            save();
            return;
        }

        String content = Files.readString(
                FILE, StandardCharsets.UTF_8);

        JSONArray array = new JSONArray(content);

        for (int i = 0; i < array.length(); i++) {

            entries.add(array.getJSONObject(i));
        }

        sortEntries();
    }

    public synchronized void addScore(
            String player,
            int score,
            boolean won) throws IOException {

        JSONObject entry = new JSONObject();

        entry.put("player", player);
        entry.put("score", score);
        entry.put("won", won);

        entry.put("date",
            LocalDateTime.now().format(
                DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss"
                )
            )
        );

        entries.add(entry);

        sortEntries();

        save();

        System.out.println(
            "Puntuacion guardada: "
            + player + " - " + score
        );
    }

    private void sortEntries() {

        entries.sort(
            Comparator.comparingInt(
                (JSONObject entry) ->
                    entry.getInt("score")
            ).reversed()
        );
    }

    private void save() throws IOException {

        Files.createDirectories(FILE.getParent());

        JSONArray array = new JSONArray();

        for (JSONObject entry : entries) {

            array.put(entry);
        }

        Path temp = FILE.resolveSibling(
                "leaderboard.tmp");

        Files.writeString(
            temp,
            array.toString(4),
            StandardCharsets.UTF_8
        );

        Files.move(
            temp,
            FILE,
            StandardCopyOption.REPLACE_EXISTING
        );
    }

    public synchronized JSONArray getTopScores(
            int limit) {

        JSONArray result = new JSONArray();

        int total = Math.min(
                limit, entries.size());

        for (int i = 0; i < total; i++) {

            JSONObject entry = new JSONObject(
                entries.get(i).toString()
            );

            entry.put("position", i + 1);

            result.put(entry);
        }

        return result;
    }

    public synchronized JSONObject getLeaderboard() {

        JSONObject response = new JSONObject();

        response.put("type", "leaderboard");
        response.put("entries", getTopScores(10));

        return response;
    }
}


package cinemaguess.udp;

import java.util.List;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONObject;

public class GameSession {

    private static final int TIME_LIMIT = 60;
    private static final int TARGET = 3;

    private List<MovieCharacter> characters;
    private final Set<String> solved = new HashSet<>();

    private int characterIndex;
    private int clueIndex;
    private int attempts;
    private int correctAnswers;
    private int score;

    private long startTime;
    private boolean finished;
    private boolean won;

    private String playerName;

    public GameSession(String playerName) {

        this.playerName = playerName;
        startGame();
    }

    public void startGame() {

        characters = CharacterRepository.shuffledCharacters();

        solved.clear();

        characterIndex = 0;
        clueIndex = 0;
        attempts = 0;
        correctAnswers = 0;
        score = 0;

        finished = false;
        won = false;

        startTime = System.nanoTime();
    }

    public int getRemainingTime() {

        long elapsed = (System.nanoTime() - startTime)
                / 1_000_000_000L;

        return (int) Math.max(0, TIME_LIMIT - elapsed);
    }

    public boolean isFinished() {

        if (!finished && getRemainingTime() <= 0) {

            finished = true;
            won = false;
        }

        return finished;
    }

    public boolean isWon() {

        return isFinished() && won;
    }

    public int getScore() {

        return score;
    }

    public String getPlayerName() {

        return playerName;
    }

    private MovieCharacter currentCharacter() {

        return characters.get(characterIndex);
    }

    public JSONObject getState() {

        JSONObject response = new JSONObject();

        boolean ended = isFinished();

        response.put("type", ended ? "result" : "game");
        response.put("player", playerName);
        response.put("score", score);
        response.put("correctAnswers", correctAnswers);
        response.put("target", TARGET);
        response.put("remainingTime", getRemainingTime());
        response.put("attempts", attempts);
        response.put("finished", ended);

        if (ended) {

            response.put("won", won);

            response.put("message", won
                    ? "Felicitaciones, ganaste!"
                    : "Tiempo agotado. Has perdido.");

            response.put("imagePath", won
                    ? "img/victoria.png"
                    : "img/derrota.png");

            response.put("continueQuestion",
                    "Deseas jugar nuevamente?");

        } else {

            MovieCharacter character = currentCharacter();

            response.put("clue",
                    character.getClues().get(clueIndex));

            response.put("clueNumber", clueIndex + 1);

            response.put("totalClues",
                    character.getClues().size());

            response.put("imagePath",
                    character.getImage());
        }

        return response;
    }

    public JSONObject guess(String answer) {

        if (isFinished()) {

            return getState();
        }

        if (answer == null || answer.isBlank()) {

            JSONObject response = getState();

            response.put("message",
                    "Debes ingresar una respuesta.");

            return response;
        }

        attempts++;

        if (currentCharacter().matches(answer)) {

            int earnedPoints = calculatePoints();

            score += earnedPoints;
            correctAnswers++;

            solved.add(currentCharacter().getName());

            if (correctAnswers >= TARGET) {

                finished = true;
                won = true;

                JSONObject response = getState();

                response.put("correct", true);
                response.put("earnedPoints", earnedPoints);

                return response;
            }

            advanceCharacter();

            JSONObject response = getState();

            response.put("correct", true);
            response.put("earnedPoints", earnedPoints);
            response.put("message", "Respuesta correcta!");

            return response;
        }

        JSONObject response = getState();

        response.put("correct", false);
        response.put("message",
                "Respuesta incorrecta. Intenta nuevamente.");

        return response;
    }

    private int calculatePoints() {

        return Math.max(10, 100 - ((attempts - 1) * 25));
    }

    public JSONObject more() {

        if (isFinished()) {

            return getState();
        }

        if (clueIndex <
                currentCharacter().getClues().size() - 1) {

            clueIndex++;

            JSONObject response = getState();

            response.put("message", "Nueva pista");

            return response;
        }

        JSONObject response = getState();

        response.put("message",
                "No hay mas pistas para este personaje.");

        return response;
    }

    public JSONObject next() {

        if (isFinished()) {

            return getState();
        }

        advanceCharacter();

        JSONObject response = getState();

        response.put("message", "Nuevo personaje");

        return response;
    }

    private void advanceCharacter() {

        do {

            characterIndex =
                    (characterIndex + 1) % characters.size();

        } while (solved.contains(
                currentCharacter().getName()));

        clueIndex = 0;
        attempts = 0;
    }
}
